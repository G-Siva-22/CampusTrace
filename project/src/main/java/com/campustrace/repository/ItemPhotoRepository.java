package com.campustrace.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.campustrace.entity.ItemPhoto;

public interface ItemPhotoRepository extends JpaRepository<ItemPhoto, Long> {
}
