package model;

import java.util.List;

/**
 * 批量评论封装类：单条评论 + 对应多张图片
 */
public class BatchComment {
    private String commentContent;       // 单条评论内容
    private List<String> imagePaths;     // 该评论对应的图片路径列表

    // Getters & Setters
    public String getCommentContent() {
        return commentContent;
    }

    public void setCommentContent(String commentContent) {
        this.commentContent = commentContent;
    }

    public List<String> getImagePaths() {
        return imagePaths;
    }

    public void setImagePaths(List<String> imagePaths) {
        this.imagePaths = imagePaths;
    }
}