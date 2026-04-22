package model;

public class CommentImage {
    private int id;
    private int commentId;  // 关联的评论ID
    private String imageUrl;  // 图片路径
    private int sortOrder;  // 新增排序字段，用于保持上传顺序
    private Integer imageReal; // 对应image_real
    private String batchId;     // 新增：批次ID
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCommentId() { return commentId; }
    public void setCommentId(int commentId) { this.commentId = commentId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    
    public Integer getImageReal() { return imageReal; }
    public void setImageReal(Integer imageReal) { this.imageReal = imageReal; }
    // 新增：batchId 的 getter/setter
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
}