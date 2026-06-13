package com.campustrace.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.campustrace.entity.ItemReport;
import com.campustrace.entity.User;
import com.campustrace.enums.ItemStatus;
import com.campustrace.enums.ItemType;

public interface ItemReportRepository extends JpaRepository<ItemReport, Long>, JpaSpecificationExecutor<ItemReport> {
	List<ItemReport> findByTypeAndStatus(ItemType type, ItemStatus status);

	List<ItemReport> findByUserOrderByCreatedAtDesc(User user);

	Page<ItemReport> findAll(Specification<ItemReport> specification, Pageable pageable);

	long countByUserAndStatus(User user, ItemStatus status);

	long countByUser(User user);

	long countByStatus(ItemStatus status);

	@Query("select r.locationName, count(r) from ItemReport r group by r.locationName order by count(r) desc")
	List<Object[]> topLocations(Pageable pageable);
}
