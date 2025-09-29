package it.exam.backoffice.board.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.exam.backoffice.board.dto.BoardDTO;
import it.exam.backoffice.board.dto.BoardSearchDTO;
import it.exam.backoffice.board.service.BoardJPAService;
import it.exam.backoffice.board.service.BoardService;
import it.exam.backoffice.security.dto.UserSecureDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
@Slf4j
public class BoardAPIController {

    private final BoardJPAService jpaService;
    private final BoardService boardService;

    @GetMapping("/board/{brdId}")
    public ResponseEntity<Map<String, Object>> getBoard(@PathVariable("brdId") int brdId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = jpaService.getBoard(brdId);

        return new ResponseEntity<>(resultMap, status);
    }

    @PostMapping("/board")
    public ResponseEntity<Map<String, Object>> writeBoard(@Valid @ModelAttribute BoardDTO.Request request, @AuthenticationPrincipal UserSecureDTO user) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;
        request.setWriter(user.getUserId());
        resultMap = jpaService.writeBoard(request);
        return new ResponseEntity<>(resultMap, status);
    }

    @PutMapping("/board/{brdId}")
    public ResponseEntity<Map<String, Object>> updateBoard(@PathVariable("brdId") int brdId,
        @Valid @ModelAttribute BoardDTO.Request request) throws Exception {

        request.setBrdId(brdId);

        Map<String, Object> resultMap = jpaService.updateBoard(request);
        return new ResponseEntity<>(resultMap, HttpStatus.OK);
    }

    @DeleteMapping("/board/{brdId}")
    public ResponseEntity<Map<String, Object>> deleteBoard(@PathVariable("brdId") int brdId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = jpaService.deleteBoard(brdId);

        return new ResponseEntity<>(resultMap, status);
    }


    @DeleteMapping("/board/file/{bfId}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable("bfId") int bfId) throws Exception {
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        resultMap = jpaService.deleteFile(bfId);

        return new ResponseEntity<>(resultMap, status);
    }

    @GetMapping("/board/file/{bfId}")
    public ResponseEntity<Resource> downFile(@PathVariable("bfId") int bfId) throws Exception {
        return jpaService.downLoadFile(bfId);
    }

    @GetMapping("/board/data")
    public ResponseEntity<Map<String, Object>> getBoardData(BoardSearchDTO searchDTO) throws Exception {
        Map<String, Object> resultMap = boardService.getBoardList(searchDTO);
        return new ResponseEntity<>(resultMap, HttpStatus.OK);
    }

    @GetMapping("/board")
    public ResponseEntity<Map<String, Object>> getBoardListDefault(BoardSearchDTO searchDTO) throws Exception {
        if (searchDTO.getSize() == 0) {
            searchDTO.setSize(10);
        }
        if (searchDTO.getSidx() == null || searchDTO.getSidx().isEmpty()) {
            searchDTO.setSidx("brdId");
        }
        if (searchDTO.getSord() == null || searchDTO.getSord().isEmpty()) {
            searchDTO.setSord("desc");
        }
        if (searchDTO.getPage() < 0) {
            searchDTO.setPage(0);
        }

        Map<String, Object> resultMap = boardService.getBoardList(searchDTO);
        
        resultMap.put("page", searchDTO.getPage());

        return new ResponseEntity<>(resultMap, HttpStatus.OK);
    }

}
