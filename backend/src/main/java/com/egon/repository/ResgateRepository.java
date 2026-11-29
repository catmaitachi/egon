package com.egon.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.egon.model.Resgate;

import jakarta.persistence.LockModeType;

public interface ResgateRepository extends JpaRepository<Resgate, String> {

    /** Vantagem, empresa e aluno aparecem em toda linha: vêm na mesma consulta. */
    @EntityGraph(attributePaths = {"troca", "troca.aluno", "troca.vantagem", "troca.vantagem.empresa"})
    List<Resgate> findByTrocaAlunoIdOrderByTrocaDataDesc(UUID aluno);

    @EntityGraph(attributePaths = {"troca", "troca.aluno", "troca.vantagem", "troca.vantagem.empresa"})
    List<Resgate> findByTrocaVantagemEmpresaIdOrderByTrocaDataDesc(UUID empresa);

    @EntityGraph(attributePaths = {"troca", "troca.aluno", "troca.vantagem", "troca.vantagem.empresa"})
    Optional<Resgate> findWithTrocaByCodigo(String codigo);

    /** Para confirmar: duas confirmações ao mesmo tempo esperam uma pela outra e só a primeira vale. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Resgate> findBloqueadoByCodigo(String codigo);

    /** Os que a tarefa diária vai expirar. */
    @Query("select r.codigo from Resgate r where r.status = com.egon.model.StatusResgate.AGUARDANDO_UTILIZACAO and r.validade < :agora")
    List<String> codigosVencidos(Instant agora);

    /** Egos gastos em resgates: os estornados voltaram para as carteiras e não contam; o cashback volta e sai da conta. */
    @Query("select coalesce(sum(r.troca.valor - r.cashback), 0) from Resgate r where r.dataEstorno is null")
    long somaResgatada();

}
