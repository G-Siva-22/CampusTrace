package com.campustrace.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campustrace.dto.response.AdminStatsResponse;
import com.campustrace.dto.response.AdminStatsResponse.LocationCount;
import com.campustrace.dto.response.ProfileResponse;
import com.campustrace.entity.User;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.UserRole;
import com.campustrace.exception.ResourceNotFoundException;
import com.campustrace.repository.ItemReportRepository;
import com.campustrace.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;
	private final ItemReportRepository reportRepository;

	public UserService(UserRepository userRepository, ItemReportRepository reportRepository) {
		this.userRepository = userRepository;
		this.reportRepository = reportRepository;
	}

	public ProfileResponse profile(Long id, User requester) {
		User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
		String email = requester.getId().equals(user.getId()) || requester.getRole() == UserRole.ADMIN ? user.getEmail() : null;
		return new ProfileResponse(user.getId(), user.getName(), email, user.getKarmaPoints(),
				reportRepository.countByUserAndStatus(user, ItemStatus.RESOLVED),
				reportRepository.countByUserAndStatus(user, ItemStatus.OPEN),
				reportRepository.countByUser(user));
	}

	public AdminStatsResponse adminStats() {
		long total = reportRepository.count();
		long open = reportRepository.countByStatus(ItemStatus.OPEN);
		long resolved = reportRepository.countByStatus(ItemStatus.RESOLVED);
		double matchRate = total == 0 ? 0 : (double) resolved / total;
		List<LocationCount> locations = reportRepository.topLocations(PageRequest.of(0, 5)).stream()
				.map(row -> new LocationCount(String.valueOf(row[0]), (Long) row[1]))
				.toList();
		return new AdminStatsResponse(total, open, resolved, matchRate, locations);
	}
}
