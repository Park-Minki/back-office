package it.exam.backoffice.board.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

public class Board {

	@Data
	public static class Request{
		private int brdId;
		private String title;
		private String contents;
		private String writer;
		private MultipartFile file;
	}
	
	@Data
	public static class Response{
		private int brdId;
		private String title;
		private String writer;
		private int readCount;
		private LocalDateTime createDate;
		private LocalDateTime modifiedDate;
	}
	
	@Data
	public static class Detail{	
		private int brdId;
		private String title;
		private String writer;
		private String contents;
		private int readCount;
		private LocalDateTime createDate;
		private LocalDateTime updateDate;

		List<BoardFiles> files;
		
		public List<BoardFiles> getFiles(){
			if(this.files == null) {
				this.files = new ArrayList<>();
			}
			return this.files;
		}
	}
	
	@Data
	public static class BoardFiles{
		
		private int bfId;
		private int brdId;
		private String fileName;
		private String storedName;
		private String filePath;
		private long fileSize;
	}
}
