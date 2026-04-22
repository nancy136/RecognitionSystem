package util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class ImageUtils {
    
    /**
     * 加载并缩放图片
     */
    public static ImageIcon loadAndScaleImage(String imagePath, int maxWidth, int maxHeight) {
        try {
            BufferedImage originalImage = ImageIO.read(new File(imagePath));
            if (originalImage == null) {
                return null;
            }
            
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            // 计算缩放比例
            double scale = Math.min((double) maxWidth / originalWidth, 
                                   (double) maxHeight / originalHeight);
            int scaledWidth = (int) (originalWidth * scale);
            int scaledHeight = (int) (originalHeight * scale);
            
            Image scaledImage = originalImage.getScaledInstance(
                scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
            
            return new ImageIcon(scaledImage);
        } catch (IOException e) {
            return null;
        }
    }
    
    /**
     * 检查文件是否为图片
     */
    public static boolean isImageFile(File file) {
        if (file.isDirectory()) {
            return false;
        }
        
        String filename = file.getName().toLowerCase();
        return filename.endsWith(".jpg") || filename.endsWith(".jpeg") || 
               filename.endsWith(".png") || filename.endsWith(".gif") || 
               filename.endsWith(".bmp");
    }
    
    /**
     * 获取图片文件大小信息
     */
    public static String getImageFileInfo(File imageFile) {
        try {
            BufferedImage image = ImageIO.read(imageFile);
            if (image != null) {
                return String.format("尺寸: %dx%d, 大小: %.1f KB",
                    image.getWidth(), image.getHeight(),
                    imageFile.length() / 1024.0);
            }
        } catch (IOException e) {
            // 忽略错误
        }
        return "无法获取图片信息";
    }
}
