package com.egon.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.egon.model.TrocaDebito;

public interface TrocaDebitoRepository extends JpaRepository<TrocaDebito, UUID> {

    List<TrocaDebito> findByTrocaId(UUID troca);
}
