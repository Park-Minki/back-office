package it.exam.backoffice.board.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import it.exam.backoffice.board.dto.BoardDTO;
import it.exam.backoffice.board.dto.BoardSearchDTO;
import it.exam.backoffice.board.mapper.BoardMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

    private final BoardMapper mapper;

    public Map<String, Object> getBoardList(BoardSearchDTO searchDTO) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();

        int total = mapper.getBoardTotal();
        List<BoardDTO.Response> boardList = new ArrayList<>();
        
        if(total > 0) {
            boardList = mapper.getBoardList(searchDTO);
        }

        resultMap.put("total", total);
        resultMap.put("content", boardList);

        return resultMap;
    }
}
