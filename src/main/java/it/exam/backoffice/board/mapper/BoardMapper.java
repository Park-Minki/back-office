package it.exam.backoffice.board.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import it.exam.backoffice.board.dto.BoardDTO;
import it.exam.backoffice.board.dto.BoardSearchDTO;

@Mapper
public interface BoardMapper {

    int getBoardTotal();
    List<BoardDTO.Response> getBoardList(BoardSearchDTO searchDTO);
}
