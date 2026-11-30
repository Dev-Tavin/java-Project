package br.com.chefia.repository;

import br.com.chefia.model.MensagemChat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemChatRepository extends JpaRepository<MensagemChat, Long> {

    List<MensagemChat> findAllByOrderByIdAsc();

    List<MensagemChat> findTop20ByOrderByIdDesc();
}
