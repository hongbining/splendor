package com.splendor.hong.web.service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.splendor.hong.web.data.SplendorGameData;

@Repository
public interface SplendorGameDataRepository extends JpaRepository<SplendorGameData, String> {

}
