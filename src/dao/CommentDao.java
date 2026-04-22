package dao;

import util.DbUtil;
import util.ImageUtils;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import model.Comment;
import model.CommentImage;

public class CommentDao {
    
    // 图片存储目录
    private static final String IMAGE_STORE_DIR = "upload_images";
    
    /**
     * 获取图片存储目录的完整路径
     */
    private String getImageStorePath() {
        return System.getProperty("user.dir") + File.separator + IMAGE_STORE_DIR;
    }
    
    /**
     * 将上传的图片复制到系统图片目录，并返回相对路径
     */
    private String copyImageToStore(String sourcePath) {
        try {
            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists()) {
                return sourcePath;
            }
            
            // 创建存储目录（如果不存在）
            File storeDir = new File(getImageStorePath());
            if (!storeDir.exists()) {
                storeDir.mkdirs();
            }
            
            // 生成新的文件名（避免重名）
            String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
            File destFile = new File(storeDir, fileName);
            
            // 复制文件
            java.nio.file.Files.copy(sourceFile.toPath(), destFile.toPath(), 
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            
            // 返回相对路径
            return IMAGE_STORE_DIR + "/" + fileName;
            
        } catch (Exception e) {
            e.printStackTrace();
            return sourcePath;
        }
    }
    
    /**
     * 将相对路径转换为绝对路径（用于显示）
     */
    public String toAbsolutePath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return "";
        }
        
        // 如果已经是绝对路径，直接返回
        if (relativePath.startsWith("/") || relativePath.contains(":")) {
            return relativePath;
        }
        
        // 如果是相对路径，拼接项目根目录
        return System.getProperty("user.dir") + File.separator + relativePath.replace("/", File.separator);
    }
    
    /**
     * 生成唯一的批次ID
     */
    public String generateBatchId() {
        return "BATCH_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8) + 
               "_" + System.currentTimeMillis();
    }
    
    /**
     * 更新评论的真实性和综合真实性结果
     */
    public boolean updateCommentRealResult(int commentId, int commentReal, int comprehensiveReal) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            String sql = "UPDATE comment SET comment_real = ?, comprehensive_real = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, commentReal);
            pstmt.setInt(2, comprehensiveReal);
            pstmt.setInt(3, commentId);
            int affectedRows = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.close(); } catch (SQLException ex) {}
            return false;
        }
    }
    
    /**
     * 更新单张图片的真实性结果
     */
    public boolean updateImageRealResult(int commentId, String imageUrl, int imageReal) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            String sql = "UPDATE comment_image SET image_real = ? WHERE comment_id = ? AND image_url = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, imageReal);
            pstmt.setInt(2, commentId);
            pstmt.setString(3, imageUrl);
            int affectedRows = pstmt.executeUpdate();
            
            pstmt.close();
            conn.close();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.close(); } catch (SQLException ex) {}
            return false;
        }
    }

    /**
     * 单条保存评论（返回评论ID）- 增加 userId 参数
     */
    public int addComment(String commentContent, String batchId, Integer userId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            String sql = "INSERT INTO comment (comment, created_at, batch_id, user_id) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, commentContent);
            pstmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            pstmt.setString(3, batchId);
            pstmt.setObject(4, userId); // 使用 setObject 处理 null 值
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            int commentId = -1;
            if (rs.next()) {
                commentId = rs.getInt(1);
            }
            rs.close();
            pstmt.close();
            conn.close();
            return commentId;
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.close(); } catch (SQLException ex) {}
            return -1;
        }
    }

    /**
     * 批量保存评论图片，并返回保存后的相对路径列表
     */
    public List<String> addCommentImages(int commentId, List<String> imagePaths, String batchId) {
        List<String> savedPaths = new ArrayList<>();
        
        if (imagePaths == null || imagePaths.isEmpty()) {
            return savedPaths;
        }       
        
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            
            String sql = "INSERT INTO comment_image (comment_id, image_url, sort_order, batch_id) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (int i = 0; i < imagePaths.size(); i++) {
                String originalPath = imagePaths.get(i);
                
                // 复制图片到系统目录，获取相对路径
                String relativePath = copyImageToStore(originalPath);
                
                pstmt.setInt(1, commentId);
                pstmt.setString(2, relativePath);
                pstmt.setInt(3, i);
                pstmt.setString(4, batchId);
                pstmt.addBatch();
                
                // **记录保存后的路径**
                savedPaths.add(relativePath);
            }
            
            int[] results = pstmt.executeBatch();
            
            pstmt.close();
            conn.close();
            return savedPaths;
            
        } catch (SQLException e) {
            System.out.println("SQL异常: " + e.getMessage());
            e.printStackTrace();
            try { 
                if (conn != null) {
                    conn.rollback();
                    conn.close();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return savedPaths;
        }
    }

    /**
     * 保留原有 addCommentWithBatchImages 方法 - 增加 userId 参数
     */
    public int addCommentWithBatchImages(String commentContent, List<String> imagePaths, String batchId, Integer userId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false); 

            String commentSql = "INSERT INTO comment (comment, created_at, batch_id, user_id) VALUES (?, ?, ?, ?)";
            PreparedStatement commentStmt = conn.prepareStatement(commentSql, PreparedStatement.RETURN_GENERATED_KEYS);
            commentStmt.setString(1, commentContent);
            commentStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            commentStmt.setString(3, batchId);
            commentStmt.setObject(4, userId);
            commentStmt.executeUpdate();

            ResultSet rs = commentStmt.getGeneratedKeys();
            int commentId = -1;
            if (rs.next()) {
                commentId = rs.getInt(1);
            }
            rs.close();
            commentStmt.close();

            if (commentId != -1 && !imagePaths.isEmpty()) {
                String imageSql = "INSERT INTO comment_image (comment_id, image_url, sort_order, batch_id) VALUES (?, ?, ?, ?)";
                PreparedStatement imageStmt = conn.prepareStatement(imageSql);
                for (int i = 0; i < imagePaths.size(); i++) {
                    String originalPath = imagePaths.get(i);
                    String relativePath = copyImageToStore(originalPath);
                    
                    imageStmt.setInt(1, commentId);
                    imageStmt.setString(2, relativePath);
                    imageStmt.setInt(3, i);
                    imageStmt.setString(4, batchId);
                    imageStmt.addBatch();
                }
                imageStmt.executeBatch();
                imageStmt.close();
            }

            conn.commit(); 
            return commentId;
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); 
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return -1;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public String  addImages(int commentId, String imageUrl, String batchId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DbUtil.getConnection();
            String sql = "INSERT INTO comment_image (comment_id, image_url, sort_order, batch_id) VALUES (?, ?, 0, ?)";
            pstmt = conn.prepareStatement(sql);
            
            String relativePath = copyImageToStore(imageUrl);
            
            pstmt.setInt(1, commentId);
            pstmt.setString(2, relativePath);
            pstmt.setString(3, batchId);
            pstmt.executeUpdate();
            return relativePath;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            closeResource(null, pstmt, conn);
        }
    }
    
    /**
     * 通用资源关闭方法
     */
    private void closeResource(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 根据批次ID查询评论列表
     */
    public List<Comment> getCommentsByBatchId(String batchId) {
        List<Comment> comments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DbUtil.getConnection();
            String sql = "SELECT * FROM comment WHERE batch_id = ? ORDER BY created_at";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, batchId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Comment comment = new Comment();
                comment.setId(rs.getInt("id"));
                comment.setContent(rs.getString("comment"));
                comment.setCreatedAt(rs.getTimestamp("created_at"));
                comment.setCommentReal(rs.getInt("comment_real"));
                comment.setComprehensiveReal(rs.getInt("comprehensive_real"));
                comment.setBatchId(rs.getString("batch_id"));
                
                // 加载该评论的图片
                comment.setImages(getImagesByCommentId(comment.getId()));
                
                comments.add(comment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResource(rs, pstmt, conn);
        }
        
        return comments;
    }
    
    /**
     * 根据评论ID查询图片列表（返回绝对路径用于显示）
     */
    public List<CommentImage> getImagesByCommentId(int commentId) {
        List<CommentImage> images = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DbUtil.getConnection();
            String sql = "SELECT * FROM comment_image WHERE comment_id = ? ORDER BY sort_order";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, commentId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                CommentImage image = new CommentImage();
                image.setId(rs.getInt("id"));
                image.setCommentId(rs.getInt("comment_id"));
                
                String relativePath = rs.getString("image_url");
                // 将相对路径转换为绝对路径（用于显示）
                String absolutePath = toAbsolutePath(relativePath);
                image.setImageUrl(absolutePath);
                
                image.setSortOrder(rs.getInt("sort_order"));
                image.setImageReal(rs.getInt("image_real"));
                image.setBatchId(rs.getString("batch_id"));
                images.add(image);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResource(rs, pstmt, conn);
        }
        
        return images;
    }
}