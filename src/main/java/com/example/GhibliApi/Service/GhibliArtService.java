package com.example.GhibliApi.Service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.GhibliApi.Client.StabilityAIClient;
import com.example.GhibliApi.DTO.TextToImageRequest;

@Service
public class GhibliArtService {

	private final StabilityAIClient stabilityAIClient;
	private final String apiKey;

	public GhibliArtService(StabilityAIClient stabilityAIClient, @Value("${stability.api.key}") String apiKey) {
		this.apiKey = apiKey;
		this.stabilityAIClient = stabilityAIClient;
	}

	public byte[] createGhibliArt(MultipartFile image, String prompt) {
		String finalPrompt = prompt + ", in the beautiful, detailed anime style of studio ghibli.";
		String engineId = "stable-diffusion-xl-1024-v1-0";
		String stylePreset = "anime";

		try {
			// Resize image to valid SDXL dimensions (1024x1024)
			MultipartFile resizedImage = resizeImageToValidDimensions(image, 1024, 1024);

			return stabilityAIClient.generateImageFromImage(
					"Bearer " + apiKey,
					engineId,
					resizedImage,
					finalPrompt,
					stylePreset);
		} catch (IOException e) {
			throw new RuntimeException("Failed to resize image", e);
		}
	}

	public byte[] createGhibliArtFromText(String prompt, String style, String size) {
		String finalPrompt = prompt + ", in the beautiful, detailed anime style of studio ghibli.";
		String engineId = "stable-diffusion-xl-1024-v1-0";
		String stylePreset = mapToValidStylePreset(style);

		// Map user requested size to valid SDXL dimensions
		int[] dimensions = mapToValidSDXLDimensions(size);
		int width = dimensions[0];
		int height = dimensions[1];

		TextToImageRequest requestPayload = new TextToImageRequest(finalPrompt, stylePreset, width, height);
		return stabilityAIClient.generateImageFromText(
				"bearer " + apiKey,
				engineId,
				requestPayload);

	}

	private int[] mapToValidSDXLDimensions(String size) {
		// Valid SDXL dimensions: 1024x1024, 1152x896, 1216x832, 1344x768, 1536x640,
		// 640x1536, 768x1344, 832x1216, 896x1152
		switch (size) {
			case "512x512":
				return new int[] { 1024, 1024 }; // Map to closest valid size
			case "768x768":
				return new int[] { 1024, 1024 }; // Map to closest valid size
			case "1024x1024":
				return new int[] { 1024, 1024 }; // Already valid
			default:
				return new int[] { 1024, 1024 }; // Default fallback
		}
	}

	private String mapToValidStylePreset(String style) {
		// Valid style presets: analog-film, anime, cinematic, comic-book, digital-art,
		// enhance, fantasy-art, isometric, line-art, low-poly, modeling-compound,
		// neon-punk, origami, photographic, pixel-art, 3d-model, tile-texture
		switch (style) {
			case "anime":
				return "anime";
			case "fantasy":
				return "fantasy-art";
			case "ghibli":
				return "anime"; // Map ghibli to anime style
			case "realistic":
				return "photographic";
			default:
				return "anime"; // Default fallback for  app
		}
	}

	private MultipartFile resizeImageToValidDimensions(MultipartFile originalImage, int targetWidth, int targetHeight)
			throws IOException {
		// Read the original image
		BufferedImage originalBufferedImage = ImageIO.read(originalImage.getInputStream());

		// Create a new BufferedImage with target dimensions
		BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);

		// Create Graphics2D object for high-quality resizing
		Graphics2D g2d = resizedImage.createGraphics();
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		// Draw the original image scaled to the target dimensions
		g2d.drawImage(originalBufferedImage, 0, 0, targetWidth, targetHeight, null);
		g2d.dispose();

		// Convert BufferedImage back to MultipartFile
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(resizedImage, "png", baos);
		byte[] imageBytes = baos.toByteArray();

		return new CustomMultipartFile(
				"image",
				originalImage.getOriginalFilename(),
				"image/png",
				imageBytes);
	}
}
