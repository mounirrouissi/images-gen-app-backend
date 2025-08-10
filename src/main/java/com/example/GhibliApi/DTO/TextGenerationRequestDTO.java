package com.example.GhibliApi.DTO;

import lombok.Data;

@Data
public class TextGenerationRequestDTO {

	public  String prompt;
	private String style;
	private String size;
	
	public String getPrompt() {
		return prompt;
	}
	public void setPrompt(String prompt) {
		this.prompt = prompt;
	}
	public String getStyle() {
		return style;
	}
	public void setStyle(String style) {
		this.style = style;
	}
	public String getSize() {
		return size;
	}
	public void setSize(String size) {
		this.size = size;
	}
}
