package it.exam.backoffice.board.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.exam.backoffice.board.entity.BoardEntity;


public interface BoardRepository extends JpaRepository<BoardEntity, Integer> {

}