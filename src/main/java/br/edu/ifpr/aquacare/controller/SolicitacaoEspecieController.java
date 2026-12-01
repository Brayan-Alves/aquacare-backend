package br.edu.ifpr.aquacare.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpr.aquacare.entity.SolicitacaoEspecie;
import br.edu.ifpr.aquacare.entity.Usuario;
import br.edu.ifpr.aquacare.enums.StatusSolicitacao;
import br.edu.ifpr.aquacare.enums.TipoEspecie;
import br.edu.ifpr.aquacare.service.SolicitacaoEspecieService;

@RestController
@RequestMapping("/solicitacao-especie")
public class SolicitacaoEspecieController {

    private final SolicitacaoEspecieService solicitacaoEspecieService;

    public SolicitacaoEspecieController(SolicitacaoEspecieService solicitacaoEspecieService) {
        this.solicitacaoEspecieService = solicitacaoEspecieService;
    }

    public record DadosRequest(TipoEspecie tipo, String nomePopular, String nomeCientifico, String observacao) {
    }

    public record SolicitacaoResponse(int idSolicitacao, TipoEspecie tipo, String nomePopular, String nomeCientifico,
            String observacao, StatusSolicitacao status, LocalDateTime dataSolicitacao, String autor) {
        public static SolicitacaoResponse from(SolicitacaoEspecie solicitacao) {
            return new SolicitacaoResponse(solicitacao.getIdSolicitacao(), solicitacao.getTipo(),
                    solicitacao.getNomePopular(), solicitacao.getNomeCientifico(), solicitacao.getObservacao(),
                    solicitacao.getStatus(), solicitacao.getDataSolicitacao(), solicitacao.getUsuario().getNome());
        }
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<Void> cadastrar(@RequestBody DadosRequest dados, @AuthenticationPrincipal Usuario usuario) {
        SolicitacaoEspecie solicitacao = new SolicitacaoEspecie();

        solicitacao.setUsuario(usuario);
        solicitacao.setTipo(dados.tipo());
        solicitacao.setNomePopular(dados.nomePopular());
        solicitacao.setNomeCientifico(dados.nomeCientifico());
        solicitacao.setObservacao(dados.observacao());

        solicitacaoEspecieService.cadastrar(solicitacao);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/pendentes")
    public ResponseEntity<List<SolicitacaoResponse>> listarPendentes() {
        List<SolicitacaoEspecie> solicitacoes = solicitacaoEspecieService.listarPendentes();
        return ResponseEntity.ok(solicitacoes.stream().map(SolicitacaoResponse::from).toList());
    }

    @PutMapping("/{id}/atender")
    public ResponseEntity<Void> atender(@PathVariable int id) {
        solicitacaoEspecieService.atender(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/recusar")
    public ResponseEntity<Void> recusar(@PathVariable int id) {
        solicitacaoEspecieService.recusar(id);
        return ResponseEntity.ok().build();
    }
}
