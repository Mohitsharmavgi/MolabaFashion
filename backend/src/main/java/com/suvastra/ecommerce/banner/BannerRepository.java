package com.suvastra.ecommerce.banner;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Long> {

    List<Banner> findByPositionAndActiveTrueOrderByDisplayOrderAsc(BannerPosition position);

    List<Banner> findAllByOrderByPositionAscDisplayOrderAsc();
}
