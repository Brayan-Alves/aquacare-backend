package br.edu.ifpr.aquacare.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpr.aquacare.entity.SolicitacaoEspecie;
import br.edu.ifpr.aquacare.enums.StatusSolicitacao;

public interface SolicitacaoEspecieRepository extends JpaRepository<SolicitacaoEspecie, Integer> {

    public List<SolicitacaoEspecie> findByStatus(StatusSolicitacao status);
}
