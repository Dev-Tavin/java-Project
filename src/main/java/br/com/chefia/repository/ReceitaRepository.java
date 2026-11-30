package br.com.chefia.repository;

import br.com.chefia.model.Receita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReceitaRepository extends JpaRepository<Receita, Long> {

    @Query("""
            select r from Receita r
            where (:termo is null or lower(r.titulo) like lower(concat('%', :termo, '%'))
                   or lower(r.ingredientes) like lower(concat('%', :termo, '%')))
              and (:categoria is null or r.categoria = :categoria)
              and (:somenteFavoritas = false or r.favorita = true)
            order by r.favorita desc, r.atualizadoEm desc
            """)
    List<Receita> buscar(@Param("termo") String termo,
                         @Param("categoria") String categoria,
                         @Param("somenteFavoritas") boolean somenteFavoritas);

    List<Receita> findByFavoritaTrueOrderByTituloAsc();
}
