package br.com.chefia.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Mensagem do chat com o Chef IA, persistida para manter o histórico da conversa. */
@Entity
@Table(name = "mensagens_chat")
public class MensagemChat {

    public enum Papel { USUARIO, ASSISTENTE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Papel papel;

    @Lob
    @Column(nullable = false)
    private String conteudo;

    private LocalDateTime criadoEm;

    protected MensagemChat() {}

    public MensagemChat(Papel papel, String conteudo) {
        this.papel = papel;
        this.conteudo = conteudo;
    }

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Papel getPapel() { return papel; }
    public String getConteudo() { return conteudo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public boolean isDoUsuario() { return papel == Papel.USUARIO; }
}
