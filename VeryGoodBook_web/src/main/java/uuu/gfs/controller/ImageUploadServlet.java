package uuu.gfs.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Image;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;

/**
 * Servlet implementation class ImageUploadServlet
 */
@WebServlet(urlPatterns = "/member/image_upload.do")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 4, // 4MB
				maxFileSize = 1024 * 1024 * 10, 	  // 10MB
				maxRequestSize = 1024 * 1024 * 50) 	  // 50MB
public class ImageUploadServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final String UPLOAD_FOLDER = "images";
	private static final String PROJECT_UPLOAD_FOLDER = Paths.get("C:\\Users\\Admin\\Desktop\\OCPJD\\VeryGoodBook_web", "src", "main", "webapp", UPLOAD_FOLDER).toString();
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public ImageUploadServlet() {
        super();
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		Customer member = (Customer)session.getAttribute("member");
		String applicationPath = request.getServletContext().getRealPath("");
		String uploadFilePath = applicationPath + UPLOAD_FOLDER;
		
		File uploadDir = new File(uploadFilePath);
		if (!uploadDir.exists()) {
			uploadDir.mkdirs();
		}
		
		for (Part part : request.getParts()) {
			String fileName = System.currentTimeMillis() + extractFileName(part);
			//System.out.println(fileName);
			if (fileName.endsWith(".jpg") || fileName.endsWith(".png")) {
				part.write(uploadFilePath + File.separator + fileName);
				
				// 檔案寫入伺服器目錄中後將圖片檔一併複製到專案目錄中
				Path source = Paths.get(uploadFilePath, fileName);
				Path destination = Paths.get(PROJECT_UPLOAD_FOLDER, fileName);
				Files.copy(source, destination);
				
				// 將檔案轉成Image類別並記錄檔案名及路徑
				Image image = new Image();
				image.setFileName(fileName);
				image.setFilePath(uploadFilePath + File.separator + fileName);
				
				// 將專案目錄中的圖片路徑位置輸入客戶資料庫以便前端帶出
				CustomerService cService = new CustomerService();
				String customerId = member.getId();
				String profilePhotoUrl = UPLOAD_FOLDER+"/"+fileName;
				try {
					member = cService.profilePhotoChange(customerId, profilePhotoUrl);
				} catch (VGBException e) {
					this.log(e.getMessage(), e); //For admin
				}
				
				// 將Image物件回傳至前端呈現
				session.setAttribute("member", member);
				request.setAttribute("image", image);
				request.getRequestDispatcher("./uploadImage_ok.jsp").forward(request, response);
				return;
			}
		}
	}
	
	private String extractFileName(Part part) {
		String contentDisp = part.getHeader("content-disposition");
		String[] tokens = contentDisp.split(";");
		for (String token : tokens) {
			if (token.trim().startsWith("filename")) {
				return token.substring(token.indexOf("=") + 2, token.length() - 1);
			}
		}
		return "";
	}

}
