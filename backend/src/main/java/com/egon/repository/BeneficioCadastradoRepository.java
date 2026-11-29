package com.egon.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.egon.model.BeneficioCadastrado;

public interface BeneficioCadastradoRepository extends JpaRepository<BeneficioCadastrado, UUID> {
}
