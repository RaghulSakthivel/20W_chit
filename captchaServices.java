
package com.bct.HOS.App;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

@Path("/v1")
public class captchaServices {

    static {
        System.setProperty("java.awt.headless", "true");
    }

    @POST
    @Produces("image/png")
    @Path("/getCaptcha")
    public Response getCaptcha(@Context HttpServletRequest request) throws IOException {

        String captchaText = generateCaptcha(6);
        request.getSession(true).setAttribute("captcha", captchaText);

        int width = 160;
        int height = 50;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            g.setColor(Color.BLACK);
            g.drawString(captchaText, 15, 35);
        } finally {
            g.dispose();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        boolean imageCreated = ImageIO.write(image, "png", baos);
        byte[] imageBytes = baos.toByteArray();

        if (!imageCreated || imageBytes.length == 0) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to generate captcha PNG")
                    .type("text/plain")
                    .build();
        }

        return Response.ok(imageBytes, "image/png")
                .header("Cache-Control", "no-store, no-cache, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", 0)
                .header("Content-Length", imageBytes.length)
                .build();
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
