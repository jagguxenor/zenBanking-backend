package com.example.NewBanking1.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.NewBanking1.entity.newBankingEntity;

public interface newBankingRepository extends JpaRepository<newBankingEntity, Long> {

	




	newBankingEntity findByName(String name);
}
