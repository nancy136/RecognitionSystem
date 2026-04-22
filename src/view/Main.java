package view;

import javax.swing.*;
import javax.swing.border.*;
import dao.CommentDao;
import model.AnalysisResult;
import model.BatchComment;
import model.CommentImage;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import view.LoginFrame; 
import javax.imageio.ImageIO;

public class Main extends JFrame {
    // 颜色常量（保留原有）
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color PRIMARY_DARK = new Color(41, 128, 185);
    private static final Color ACCENT_COLOR = new Color(231, 76, 60);
    private static final Color LIGHT_GRAY = new Color(245, 245, 245);
    private static final Color MEDIUM_GRAY = new Color(220, 220, 220);
    private static final Color TEXT_COLOR = new Color(50, 50, 50);

    // 批量上传核心数据：存储多条评论（每条对应多张图片）
    private java.util.List<BatchComment> batchCommentList = new java.util.ArrayList<>();
    // 评论列表面板（用于展示/编辑多条评论）
    private JPanel commentListPanel;
    private JButton addCommentItemBtn;
    private JButton batchUploadBtn;
    private JLabel statusLabel;

    private CommentDao commentDao;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.put("Label.font", new Font("微软雅黑", Font.PLAIN, 12));
                UIManager.put("Button.font", new Font("微软雅黑", Font.PLAIN, 12));
                UIManager.put("TextField.font", new Font("微软雅黑", Font.PLAIN, 12));
                UIManager.put("TextArea.font", new Font("微软雅黑", Font.PLAIN, 12));
                
                // 启动登录页，而不是直接启动 Main
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Main() {
        commentDao = new CommentDao();
        
        // 创建图片存储目录
        File imageDir = new File("upload_images");
        if (!imageDir.exists()) {
            imageDir.mkdirs();
        }
        
        initUI();
    }

    /**
     * 初始化批量上传界面
     */
    private void initUI() {
        setTitle("虚拟评论识别系统-批量上传");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(LIGHT_GRAY);

        // 顶部操作栏：添加评论项、批量上传按钮
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setOpaque(false);

        addCommentItemBtn = createStyledButton("添加评论项");
        addCommentItemBtn.addActionListener(e -> addNewCommentItem());

        batchUploadBtn = createStyledButton("批量上传并分析");
        batchUploadBtn.setBackground(ACCENT_COLOR);
        batchUploadBtn.addActionListener(e -> batchUpload());

        statusLabel = new JLabel("就绪 | 当前评论数：0");
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        topBar.add(addCommentItemBtn);
        topBar.add(batchUploadBtn);
        topBar.add(Box.createHorizontalGlue());
        topBar.add(statusLabel);

        // 评论列表面板（滚动容器）
        commentListPanel = new JPanel();
        commentListPanel.setLayout(new BoxLayout(commentListPanel, BoxLayout.Y_AXIS));
        commentListPanel.setOpaque(false);
        JScrollPane commentScroll = new JScrollPane(commentListPanel);
        commentScroll.setBorder(new TitledBorder(
                BorderFactory.createLineBorder(MEDIUM_GRAY),
                "批量评论列表",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 14),
                TEXT_COLOR
        ));
        commentScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // 组装主面板
        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(commentScroll, BorderLayout.CENTER);
        getContentPane().add(mainPanel);

        // 初始化添加一条评论项
        addNewCommentItem();
    }

    /**
     * 添加新的评论项（包含评论输入框+图片选择+预览）
     */
    private void addNewCommentItem() {
        // 单条评论项面板
        JPanel commentItemPanel = new JPanel(new BorderLayout(10, 10));
        commentItemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MEDIUM_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        commentItemPanel.setBackground(Color.WHITE);
        commentItemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // 1. 评论内容输入区
        JPanel commentContentPanel = new JPanel(new BorderLayout(5, 5));
        commentContentPanel.setOpaque(false);
        JLabel contentLabel = new JLabel("评论内容：");
        JTextArea commentTextArea = new JTextArea(3, 50);
        commentTextArea.setLineWrap(true);
        commentTextArea.setWrapStyleWord(true);
        commentTextArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MEDIUM_GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        commentContentPanel.add(contentLabel, BorderLayout.WEST);
        commentContentPanel.add(new JScrollPane(commentTextArea), BorderLayout.CENTER);

        // 2. 图片选择区
        JPanel imageSelectPanel = new JPanel(new BorderLayout(5, 5));
        imageSelectPanel.setOpaque(false);

        // 图片选择按钮+数量提示
        JPanel imageBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        imageBtnPanel.setOpaque(false);
        JButton browseImageBtn = createStyledButton("选择图片");
        JButton clearImageBtn = createStyledButton("清空图片");
        clearImageBtn.setBackground(ACCENT_COLOR);
        JLabel imageCountLabel = new JLabel("已选图片：0张");

        // 图片预览面板 - 初始显示暂无图片
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(MEDIUM_GRAY),
                "图片预览",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("微软雅黑", Font.PLAIN, 12),
                TEXT_COLOR
        ));
        previewPanel.setBackground(Color.WHITE);
        JLabel emptyPreviewLabel = new JLabel("暂无图片", SwingConstants.CENTER);
        previewPanel.add(emptyPreviewLabel, BorderLayout.CENTER);

        // 存储当前评论项的图片路径
        java.util.List<String> imagePaths = new java.util.concurrent.CopyOnWriteArrayList<>();

        // **提前创建 BatchComment 对象**
        BatchComment batchComment = new BatchComment();
        batchComment.setCommentContent(commentTextArea.getText().trim());
        batchComment.setImagePaths(new ArrayList<>(imagePaths));
        batchCommentList.add(batchComment);

        // 选择图片按钮逻辑
        browseImageBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setMultiSelectionEnabled(true);
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                @Override
                public boolean accept(File file) {
                    if (file.isDirectory()) return true;
                    String name = file.getName().toLowerCase();
                    return name.endsWith(".jpg") || name.endsWith(".png") || 
                           name.endsWith(".jpeg") || name.endsWith(".gif");
                }

                @Override
                public String getDescription() {
                    return "图片文件 (*.jpg, *.png, *.jpeg, *.gif)";
                }
            });

            if (fileChooser.showOpenDialog(Main.this) == JFileChooser.APPROVE_OPTION) {
                for (File file : fileChooser.getSelectedFiles()) {
                    String path = file.getAbsolutePath();
                    if (!imagePaths.contains(path)) {
                        imagePaths.add(path);
                    }
                }
                imageCountLabel.setText("已选图片：" + imagePaths.size() + "张");
                
                // **更新 batchComment 中的图片路径**
                batchComment.setImagePaths(new ArrayList<>(imagePaths));
                
                // 更新预览
                updateImagePreviewSafely(previewPanel, imagePaths);
            }
        });

        // 清空图片按钮逻辑
        clearImageBtn.addActionListener(e -> {
            imagePaths.clear();
            imageCountLabel.setText("已选图片：0张");
            
            // **更新 batchComment 中的图片路径**
            batchComment.setImagePaths(new ArrayList<>(imagePaths));
            
            // 清空后显示暂无图片
            previewPanel.removeAll();
            previewPanel.add(new JLabel("暂无图片", SwingConstants.CENTER), BorderLayout.CENTER);
            previewPanel.revalidate();
            previewPanel.repaint();
        });

        // 删除当前评论项按钮
        JButton deleteItemBtn = new JButton("删除此评论项");
        deleteItemBtn.setForeground(Color.WHITE);
        deleteItemBtn.setBackground(ACCENT_COLOR);
        deleteItemBtn.setBorderPainted(false);
        deleteItemBtn.addActionListener(e -> {
            commentListPanel.remove(commentItemPanel);
            
            // 从列表中删除
            batchCommentList.remove(batchComment);
            
            updateStatusLabel();
            commentListPanel.revalidate();
            commentListPanel.repaint();
        });

        // 组装图片选择区
        imageBtnPanel.add(browseImageBtn);
        imageBtnPanel.add(clearImageBtn);
        imageBtnPanel.add(imageCountLabel);
        imageBtnPanel.add(Box.createHorizontalGlue());
        imageBtnPanel.add(deleteItemBtn);
        imageSelectPanel.add(imageBtnPanel, BorderLayout.NORTH);
        imageSelectPanel.add(previewPanel, BorderLayout.CENTER);

        // 组装单条评论项
        commentItemPanel.add(commentContentPanel, BorderLayout.NORTH);
        commentItemPanel.add(imageSelectPanel, BorderLayout.CENTER);

        // 添加到评论列表
        commentListPanel.add(commentItemPanel);
        commentListPanel.add(Box.createVerticalStrut(10));

        // 监听评论内容变化，更新batchCommentList中的数据
        commentTextArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                String newContent = commentTextArea.getText().trim();
                batchComment.setCommentContent(newContent);
            }
            
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });

        updateStatusLabel();
        commentListPanel.revalidate();
        commentListPanel.repaint();
    }

  

	/**
     * 更新图片预览面板
     */
    private void updateImagePreviewSafely(JPanel previewPanel, List<String> imagePaths) {
        previewPanel.removeAll();
        
        if (imagePaths == null || imagePaths.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无图片", SwingConstants.CENTER);
            previewPanel.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JPanel imagesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
            int successCount = 0;
            
            for (String path : imagePaths) {
                try {
                    File imgFile = new File(path);
                    if (!imgFile.exists()) {
                        addErrorLabel(imagesPanel, "文件不存在", path);
                        continue;
                    }
                    
                    BufferedImage img = ImageIO.read(imgFile);
                    if (img == null) {
                        addErrorLabel(imagesPanel, "无效图片", path);
                        continue;
                    }
                    
                    // 成功读取图片
                    Image scaled = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    JLabel imgLabel = new JLabel(new ImageIcon(scaled));
                    imgLabel.setToolTipText(path);
                    imagesPanel.add(imgLabel);
                    successCount++;
                    
                } catch (IOException e) {
                    addErrorLabel(imagesPanel, "读取失败", path);
                    e.printStackTrace();
                }
            }
            
            // 如果没有成功加载任何图片
            if (successCount == 0 && imagesPanel.getComponentCount() > 0) {
                // 已经有错误提示了，不需要额外操作
            } else if (successCount == 0) {
                JLabel errorLabel = new JLabel("所有图片都无法预览", SwingConstants.CENTER);
                errorLabel.setForeground(Color.RED);
                imagesPanel.add(errorLabel);
            }
            
            JScrollPane scroll = new JScrollPane(imagesPanel);
            scroll.setPreferredSize(new Dimension(800, 150));
            previewPanel.add(scroll, BorderLayout.CENTER);
        }
        
        previewPanel.revalidate();
        previewPanel.repaint();
    }

    /**
     * 添加错误标签到预览面板
     */
    private void addErrorLabel(JPanel panel, String message, String path) {
        JLabel errorLabel = new JLabel(message, SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        errorLabel.setToolTipText(path);
        errorLabel.setPreferredSize(new Dimension(100, 100));
        errorLabel.setBorder(BorderFactory.createLineBorder(Color.RED));
        panel.add(errorLabel);
    }
    /**
     * 批量上传核心逻辑
     */
    private void batchUpload() {
        // 1. 数据校验
        List<BatchComment> validComments = new ArrayList<>();
        for (BatchComment bc : batchCommentList) {
            String content = bc.getCommentContent();
            List<String> images = bc.getImagePaths();
            
            // 仅校验评论内容非空
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "存在空的评论内容，请完善后上传！");
                return;
            }
            
            // 检查图片文件是否存在
            if (!images.isEmpty()) {
                for (String imgPath : images) {
                    if (!new File(imgPath).exists()) {
                        JOptionPane.showMessageDialog(this, "图片文件不存在：" + imgPath);
                        return;
                    }
                }
            }
            
            validComments.add(bc);
        }

        if (validComments.isEmpty()) {
            JOptionPane.showMessageDialog(this, "无有效评论数据，请添加评论项！");
            return;
        }

        // 2. 生成唯一的批次ID
        String batchId = commentDao.generateBatchId();

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                for (BatchComment bc : validComments) {
                    // 保存单条评论
                	// 获取当前登录用户的ID
                	Integer currentUserId = LoginFrame.currentAdmin != null ? LoginFrame.currentAdmin.getId() : null;

                	// 保存评论时传入用户ID
                	int commentId = commentDao.addComment(bc.getCommentContent(), batchId, currentUserId);
                    if (commentId == -1) {
                        return false;
                    }
                    
                    // **保存图片并获取保存后的路径列表**
                    List<String> savedPaths = commentDao.addCommentImages(commentId, bc.getImagePaths(), batchId);
                    
                    // 评论真实性判定
                    int commentReal = bc.getCommentContent().length() >= 5 ? 1 : 0;
                    
                    // **用保存后的路径更新图片真实性**
                    int imageRealCount = 0;
                    for (int i = 0; i < savedPaths.size(); i++) {
                        String savedPath = savedPaths.get(i);
                        
                        // 用原始路径获取文件大小（因为原始路径还存在）
                        String originalPath = bc.getImagePaths().get(i);
                        File imgFile = new File(originalPath);
                        long sizeKB = imgFile.length() / 1024;
                        int imgReal = sizeKB >= 10 ? 1 : 0;
                                                
                        // **用保存后的路径更新**
                        boolean updateResult = commentDao.updateImageRealResult(commentId, savedPath, imgReal);
                        
                        if (imgReal == 1) imageRealCount++;
                    }
                    
                    // 综合真实性判定
                    int comprehensiveReal = (commentReal == 1 && imageRealCount >= savedPaths.size()/2) ? 1 : 0;
                    
                    // 写入评论的真实性和综合真实性结果
                    commentDao.updateCommentRealResult(commentId, commentReal, comprehensiveReal);
                    
                    Thread.sleep(500);
                }
                return true;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    boolean success = get();
                    if (success) {
                        // **上传成功后执行分析逻辑**
                        List<AnalysisResult> analysisResults = analyzeComments(validComments, batchId);
                        
                        // **打开分析结果页面**
                        SwingUtilities.invokeLater(() -> {
                            AnalysisResultFrame resultFrame = new AnalysisResultFrame(Main.this, analysisResults);
                            resultFrame.setVisible(true);
                        });

                        JOptionPane.showMessageDialog(Main.this, 
                            "批量上传并分析完成！\n批次ID: " + batchId, 
                            "上传成功", 
                            JOptionPane.INFORMATION_MESSAGE);

                        // 清空表单
                        commentListPanel.removeAll();
                        batchCommentList.clear();
                        updateStatusLabel();
                        commentListPanel.revalidate();
                        commentListPanel.repaint();
                    } else {
                        JOptionPane.showMessageDialog(Main.this, "批量上传失败，请重试！");
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(Main.this, "上传异常：" + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
    /**
     * 更新状态标签（显示当前评论数）
     */
    private void updateStatusLabel() {
        statusLabel.setText("就绪 | 当前评论数：" + batchCommentList.size());
    }

    /**
     * 创建样式统一的按钮
     */
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        btn.setBackground(PRIMARY_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(100, 30));
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PRIMARY_DARK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY_COLOR);
            }
        });
        return btn;
    }

    /**
     * 分析评论+图片的真实性
     */
    private List<AnalysisResult> analyzeComments(List<BatchComment> validComments, String batchId) {
        List<AnalysisResult> analysisResults = new ArrayList<>();

        for (BatchComment bc : validComments) {
            String commentContent = bc.getCommentContent();
            List<String> imagePaths = bc.getImagePaths();  // 这里应该是保存后的路径

            // 1. 判定评论真实性
            int commentReal = commentContent.length() >= 5 ? 1 : 0;

            // 2. 判定每张图片真实性
            List<AnalysisResult.ImageAnalysisResult> imageResults = new ArrayList<>();
            int imageRealCount = 0;

            for (String savedPath : imagePaths) {
                // 将相对路径转换为绝对路径才能读取文件
                String absolutePath = commentDao.toAbsolutePath(savedPath);
                File imgFile = new File(absolutePath);
                
                long sizeKB = imgFile.exists() ? imgFile.length() / 1024 : 0;
                int imgReal = sizeKB >= 10 ? 1 : 0;
                String reason = sizeKB >= 10 ? 
                        "图片大小" + sizeKB + "KB ≥ 10KB" : 
                        "图片大小" + sizeKB + "KB < 10KB";
                
                imageResults.add(new AnalysisResult.ImageAnalysisResult(savedPath, imgReal, reason));
                if (imgReal == 1) imageRealCount++;
            }

            // 3. 综合判定
            int comprehensiveReal = 0;
            if (imagePaths.isEmpty()) {
                comprehensiveReal = commentReal;  // 无图片时只看评论
            } else {
                comprehensiveReal = (commentReal == 1 && imageRealCount >= imagePaths.size()/2) ? 1 : 0;
            }

            // 4. 封装分析结果
            AnalysisResult result = new AnalysisResult(
                commentContent, 
                commentReal, 
                comprehensiveReal, 
                imageResults
            );
            result.setBatchId(batchId);
            analysisResults.add(result);
            
        }

        return analysisResults;
    }
}