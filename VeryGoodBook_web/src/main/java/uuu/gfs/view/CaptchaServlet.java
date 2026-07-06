package uuu.gfs.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class CaptchaServlet
 */
@WebServlet(urlPatterns = {"/images/captcha_login.png"}, loadOnStartup = 10) // 字串代入組成URL http://localhost:8080/gfs/images/captcha_login.png 因此/不可省略，urlPatterns可以省略
public class CaptchaServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private int len = 6,  width = 16 * 2 + 18 * len,  height = 50;
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CaptchaServlet() {
        super();
        // Auto-generated constructor stub
        System.out.println("CaptchaServlet建立了一個物件");
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 * 先用亂數產生隨機英數字組合
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//1.不須取得request中的FormData       
        //2.用亂數產生len個英數字的字元
        String captcha = "";
        Random random = new Random();
        for(int i=0;i<len;i++) {
            int data = random.nextInt(62); //產生0~62; 0~9數字; 10~35為A~Z; 36~62為a~z
            if(data<10) {
            	data = data+'0';
            }else if(data>=10 && data<36) {
            	data = data-10+'A';
            }else {
            	data = data-36+'a';
            }
            captcha = captcha + ((char)data);
        }
        //System.out.printf("captcha: %s\n", captcha);
		
        //使用session讓這個字串被LoginServlet和CaptchaServlet兩個請求都可以用到
        HttpSession session = request.getSession();
        session.setAttribute("captcha", captcha);
		
        //繪製圖片(Draw image)		
        BufferedImage image = generateImage(captcha, width, height); //generateImage()方法從下面取用
		
        //3.讓圖片透過response的位元串流輸出到前端
        response.setContentType("image/png");
        try (ServletOutputStream outStream = response.getOutputStream();){   //將影像輸出到前端
            ImageIO.write(image, "PNG", outStream);
        }
	}
	
	/**
	 * 
	 * @param rand
	 * @param width
	 * @param height
	 * @return
	 */
	private BufferedImage generateImage(String rand, int width, int height) {
        //開始建立圖片
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();   //取得影像繪圖區

        //畫出背景方塊
        g.setColor(getRandomColor(200, 250)); //設定繪圖區背景色，數字越大越淺
        g.fillRect(0, 0, width, height);    //在繪圖區畫個長方型

        //畫干擾線讓背景雜亂
        Random random = new Random();
        //g.setColor(getRandomColor(170, 210)); //數字越小越深
        for (int i = 0; i<155; i++) {
        	g.setColor(getRandomColor(100, 210)); //放在for迴圈中，每次迴圈都重新取值，線條顏色會更亂
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int xl = random.nextInt(12);
            int yl = random.nextInt(12);
            g.drawLine(x, y, x + xl, y + yl);
        }

        //畫出認證文字
        g.setFont(new Font("Consolas", Font.PLAIN, 30));//設定字體
        g.setColor(getRandomColor(20, 140));
        //將認證文字畫到image中
        g.drawString(rand, 18, 36); // 18, 36是x,y座標，設定可移動在圖片上的定位
        g.dispose();
        return image;
    }
	
	/**
	 * 
	 * @param fc
	 * @param bc
	 * @return
	 */
    private Color getRandomColor(int fc, int bc) {
        //在參數設定的範圍內，隨機產生顏色
        Random random = new Random();
        if (fc > 255) fc = 255;
        if (bc > 255) bc = 255;
        int r = fc + random.nextInt(bc - fc);
        int g = fc + random.nextInt(bc - fc);
        int b = fc + random.nextInt(bc - fc);
        return new Color(r, g, b);
    }
}
