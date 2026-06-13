package com.campustrace.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.campustrace.dto.request.CreateReportRequest;
import com.campustrace.dto.request.UpdateReportStatusRequest;
import com.campustrace.dto.response.PagedResponse;
import com.campustrace.dto.response.ReportResponse;
import com.campustrace.entity.ItemPhoto;
import com.campustrace.entity.ItemReport;
import com.campustrace.entity.User;
import com.campustrace.enums.ItemCategory;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;
import com.campustrace.enums.UserRole;
import com.campustrace.exception.BadRequestException;
import com.campustrace.exception.ResourceNotFoundException;
import com.campustrace.exception.UnauthorizedException;
import com.campustrace.repository.ItemReportRepository;

import jakarta.persistence.criteria.Predicate;

@Service
@Transactional
public class ItemReportService {

	private final ItemReportRepository reportRepository;
	private final MatchingService matchingService;
	private final Path uploadDir;

	public ItemReportService(ItemReportRepository reportRepository, MatchingService matchingService,
			@Value("${campustrace.upload-dir}") String uploadDir) {
		this.reportRepository = reportRepository;
		this.matchingService = matchingService;
		this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
	}

	public ReportResponse create(CreateReportRequest request, User user) {
		return create(request, List.of(), user);
	}

	public ReportResponse create(CreateReportRequest request, List<MultipartFile> photos, User user) {
		ItemReport report = new ItemReport();
		report.setUser(user);
		report.setType(request.type());
		report.setTitle(request.title());
		report.setDescription(request.description());
		report.setCategory(request.category());
		report.setLocationName(request.locationName());
		report.setItemTime(request.itemTime());
		report.setHeldBySecurity(Boolean.TRUE.equals(request.heldBySecurity()));
		report = reportRepository.save(report);
		savePhotos(report, photos == null ? List.of() : photos);
		report = reportRepository.save(report);
		int matchesFound = matchingService.matchNewReport(report).size();
		return toResponse(report, matchesFound);
	}

	private void savePhotos(ItemReport report, List<MultipartFile> photos) {
		if (photos.isEmpty()) {
			return;
		}
		try {
			Files.createDirectories(uploadDir);
			for (MultipartFile photo : photos) {
				if (photo.isEmpty()) {
					continue;
				}
				String contentType = photo.getContentType();
				if (contentType == null || !contentType.startsWith("image/")) {
					throw new BadRequestException("Only image uploads are allowed");
				}
				String original = photo.getOriginalFilename() == null ? "photo" : photo.getOriginalFilename();
				String extension = "";
				int dot = original.lastIndexOf('.');
				if (dot >= 0) {
					extension = original.substring(dot).replaceAll("[^A-Za-z0-9.]", "");
				}
				String filename = "report-" + report.getId() + "-" + UUID.randomUUID() + extension;
				Path destination = uploadDir.resolve(filename).normalize();
				photo.transferTo(destination);

				ItemPhoto itemPhoto = new ItemPhoto();
				itemPhoto.setReport(report);
				itemPhoto.setStorageUrl("/uploads/" + filename);
				report.getPhotos().add(itemPhoto);
			}
		} catch (IOException ex) {
			throw new BadRequestException("Could not store uploaded image");
		}
	}

	@Transactional(readOnly = true)
	public PagedResponse<ReportResponse> search(ItemType type, ItemCategory category, ItemStatus status,
			String locationName, String keyword, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<ItemReport> reports = reportRepository.findAll(spec(type, category, status, locationName, keyword), pageable);
		return new PagedResponse<>(reports.map(report -> toResponse(report, null)).toList(), reports.getNumber(),
				reports.getSize(), reports.getTotalElements(), reports.getTotalPages(), reports.isLast());
	}

	@Transactional(readOnly = true)
	public ItemReport getEntity(Long id) {
		return reportRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Report not found"));
	}

	@Transactional(readOnly = true)
	public ReportResponse get(Long id) {
		return toResponse(getEntity(id), null);
	}

	@Transactional(readOnly = true)
	public List<ReportResponse> myReports(User user) {
		return reportRepository.findByUserOrderByCreatedAtDesc(user).stream()
				.map(report -> toResponse(report, null))
				.toList();
	}

	public ReportResponse updateStatus(Long id, UpdateReportStatusRequest request, User user) {
		ItemReport report = getEntity(id);
		if (!report.getUser().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
			throw new UnauthorizedException("Only the report owner or an admin can update this report");
		}
		report.setStatus(request.status());
		return toResponse(reportRepository.save(report), null);
	}

	public ReportResponse adminUpdateStatus(Long id, UpdateReportStatusRequest request) {
		ItemReport report = getEntity(id);
		report.setStatus(request.status());
		return toResponse(reportRepository.save(report), null);
	}

	@Transactional(readOnly = true)
	public PagedResponse<ReportResponse> adminReports(ItemStatus status, int page, int size) {
		return search(null, null, status, null, null, page, size);
	}

	public ReportResponse toResponse(ItemReport report, Integer matchesFound) {
		List<String> photoUrls = new ArrayList<>();
		report.getPhotos().forEach(photo -> photoUrls.add(photo.getStorageUrl()));
		return new ReportResponse(report.getId(), report.getUser().getId(), report.getUser().getName(), report.getType(),
				report.getTitle(), report.getDescription(), report.getCategory(), report.getLocationName(),
				report.getItemTime(), report.getStatus(), report.getHeldBySecurity(), !report.getPhotos().isEmpty(),
				photoUrls, report.getCreatedAt(), report.getExpiresAt(), matchesFound);
	}

	private Specification<ItemReport> spec(ItemType type, ItemCategory category, ItemStatus status, String locationName,
			String keyword) {
		return (root, query, cb) -> {
			Predicate predicate = cb.conjunction();
			if (type != null) {
				predicate = cb.and(predicate, cb.equal(root.get("type"), type));
			}
			if (category != null) {
				predicate = cb.and(predicate, cb.equal(root.get("category"), category));
			}
			if (status != null) {
				predicate = cb.and(predicate, cb.equal(root.get("status"), status));
			}
			if (locationName != null && !locationName.isBlank()) {
				predicate = cb.and(predicate, cb.like(cb.lower(root.get("locationName")),
						"%" + locationName.toLowerCase() + "%"));
			}
			if (keyword != null && !keyword.isBlank()) {
				String term = "%" + keyword.toLowerCase() + "%";
				predicate = cb.and(predicate,
						cb.or(cb.like(cb.lower(root.get("title")), term), cb.like(cb.lower(root.get("description")), term)));
			}
			return predicate;
		};
	}
}
