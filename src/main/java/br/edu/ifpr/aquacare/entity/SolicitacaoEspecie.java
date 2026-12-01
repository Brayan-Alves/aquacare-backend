package br.edu.ifpr.aquacare.entity;

import java.time.LocalDateTime;

import br.edu.ifpr.aquacare.enums.StatusSolicitacao;
import br.edu.ifpr.aquacare.enums.TipoEspecie;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "solicitacao_especie")
@Getter
@Setter
public class SolicitacaoEspecie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitacao", nullable = false)
    private int idSolicitacao;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEspecie tipo;

    @Column(nullable = false, length = 100)
    private String nomePopular;

    @Column(length = 100)
    private String nomeCientifico;

    @Column(length = 255)
    private String observacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao;

    @PrePersist
    public void prePersist() {
        this.dataSolicitacao = LocalDateTime.now();
        if (this.status == null) {
            this.status = StatusSolicitacao.PENDENTE;
        }
    }
}
