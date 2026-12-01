package br.edu.ifpr.aquacare.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifpr.aquacare.entity.SolicitacaoEspecie;
import br.edu.ifpr.aquacare.enums.StatusSolicitacao;
import br.edu.ifpr.aquacare.repository.SolicitacaoEspecieRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class SolicitacaoEspecieService {

    private final SolicitacaoEspecieRepository solicitacaoEspecieRepository;

    public SolicitacaoEspecieService(SolicitacaoEspecieRepository solicitacaoEspecieRepository) {
        this.solicitacaoEspecieRepository = solicitacaoEspecieRepository;
    }

    public SolicitacaoEspecie cadastrar(SolicitacaoEspecie solicitacao) {
        return solicitacaoEspecieRepository.save(solicitacao);
    }

    public SolicitacaoEspecie buscarPorId(int id) {
        return solicitacaoEspecieRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitação de espécie não encontrada."));
    }

    public List<SolicitacaoEspecie> listarPendentes() {
        return solicitacaoEspecieRepository.findByStatus(StatusSolicitacao.PENDENTE);
    }

    public SolicitacaoEspecie atender(int id) {
        SolicitacaoEspecie solicitacao = buscarPorId(id);
        solicitacao.setStatus(StatusSolicitacao.ATENDIDA);
        return solicitacaoEspecieRepository.save(solicitacao);
    }

    public SolicitacaoEspecie recusar(int id) {
        SolicitacaoEspecie solicitacao = buscarPorId(id);
        solicitacao.setStatus(StatusSolicitacao.RECUSADA);
        return solicitacaoEspecieRepository.save(solicitacao);
    }
}
