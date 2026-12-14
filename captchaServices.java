
package com.bct.HOS.App;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

import com.bct.HOS.App.utils.DBConnector;

@Path("/v1")
public class captchaServices {

	private Connection conn = null;
	private DBConnector dbc = null;
	private String schema = null;

	public captchaServices() {
		dbc = new DBConnector();
		conn = dbc.getConnection();
		schema = dbc.getSchema();
	}

//    @POST
//    @Path("/getCaptcha")
//    @Consumes("*/*")
//    @Produces("image/png")

	@POST
	@Consumes({ "application/json" })
	@Produces("image/png")
	@Path("/getCaptcha")
	public void getCaptcha(@Context HttpServletRequest request, @Context HttpServletResponse response)
			throws IOException, SQLException {

//		System.out.println("ENTERED CAPTCA METHOD");

//		String captchaText = generateCaptcha(6);
//
//		request.getSession().setAttribute("captcha", captchaText);
		
		System.out.println("STEP 1: ENTERED CAPTCHA METHOD");

		String captchaText = generateCaptcha(6);

		System.out.println("STEP 2: CAPTCHA GENERATED: " + captchaText);

		request.getSession().setAttribute("captcha", captchaText);

		System.out.println("STEP 3: CAPTCHA SAVED IN SESSION");

//       the above line is for incase we need to save capcha in session means we can use this 

//        String sql = "INSERT INTO "+schema+".CAPTCHA_DETAILS "
//                + "(CAPTCHA_TEXT, CREATED_DATE, IS_USED) "
//                + "VALUES (?, ?, CURRENT_TIMESTAMP, ?)";
//
//     PreparedStatement ps = conn.prepareStatement(sql);
//
//     ps.setString(1, captchaText);
//     ps.setString(2, "N");
//
//     int result = ps.executeUpdate();
//
//     if (result > 0) {
//         System.out.println("CAPTCHA inserted successfully");
//     }

		int width = 160;
		int height = 50;

		System.out.println("STEP 4: STARTING IMAGE CREATION");
		
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		
		System.out.println("STEP 5: IMAGE CREATED");

		Graphics2D g = image.createGraphics();
		System.out.println("STEP 5.1");
		g.setColor(Color.WHITE);
		System.out.println("STEP 5.2");
		g.fillRect(0, 0, width, height);
		System.out.println("STEP 5.3");

		g.setFont(new Font("Arial", Font.BOLD, 28));
		System.out.println("STEP 5.4");
		g.setColor(Color.BLACK);
		System.out.println("STEP 5.5");
//		g.drawString(captchaText, 15, 35);
		
		try {
		    System.out.println("BEFORE DRAWSTRING");

		    g.drawString(captchaText, 15, 35);

		    System.out.println("AFTER DRAWSTRING");

		} catch (Throwable e) {
		    e.printStackTrace();
		}
		
		System.out.println("STEP 5.6");

		g.dispose();

		System.out.println("STEP 6: GRAPHICS COMPLETED");
// Generate PNG in memory
		ByteArrayOutputStream baos = new ByteArrayOutputStream();

		boolean imageCreated = ImageIO.write(image, "png", baos);

		System.out.println("STEP 7: PNG WRITER RESULT: " + imageCreated);
		
		byte[] imageBytes = baos.toByteArray();
		

		System.out.println("PNG size: " + imageBytes.length);

		System.out.println("PNG signature: " +
		        String.format("%02X %02X %02X %02X %02X %02X %02X %02X",
		        imageBytes[0], imageBytes[1], imageBytes[2], imageBytes[3],
		        imageBytes[4], imageBytes[5], imageBytes[6], imageBytes[7]));
				
		response.reset();

		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("image/png");
		response.setHeader("Cache-Control","no-store, no-cache, must-revalidate");
		response.setHeader("Pragma", "no-cache");
		response.setDateHeader("Expires", 0);
		response.setContentLength(imageBytes.length);

		ServletOutputStream outputStream = response.getOutputStream();

		outputStream.write(imageBytes);
		outputStream.flush();

	}

	private String generateCaptcha(int length) {

		String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

		SecureRandom random = new SecureRandom();

		StringBuilder captcha = new StringBuilder();

		for (int i = 0; i < length; i++) {
			captcha.append(chars.charAt(random.nextInt(chars.length())));
		}

		return captcha.toString();
	}
}
