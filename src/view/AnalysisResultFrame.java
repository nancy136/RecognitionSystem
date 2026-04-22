package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import model.AnalysisResult;
import util.ImageUtils;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 分析结果展示页面
 */
public class AnalysisResultFrame extends JDialog {
    // 颜色常量
    private static final Color REAL_COLOR = new Color(46, 204, 113);    // 真实-绿色
    private static final Color FAKE_COLOR = new Color(231, 76, 60);     // 虚假-红色
    private static final Color LIGHT_GRAY = new Color(245, 245, 245);
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219); // 蓝色

    private String batchId;  // 批次ID
    private JFrame parentFrame;

    public AnalysisResultFrame(JFrame parent, List<AnalysisResult> analysisResults) {
        super(parent, "虚拟评论识别系统-分析结果", ModalityType.APPLICATION_MODAL);
        this.parentFrame = parent;
        
        // 从第一个分析结果中获取批次ID（假设同一批次的批次ID相同）
        if (analysisResults != null && !analysisResults.isEmpty()) {
            this.batchId = analysisResults.get(0).getBatchId();
        }
        
        initUI(analysisResults);
    }
    
    private void initUI(List<AnalysisResult> analysisResults) {
        setTitle("虚拟评论识别系统-分析结果");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(LIGHT_GRAY);

        // 结果列表面板（滚动）
        JPanel resultListPanel = new JPanel();
        resultListPanel.setLayout(new BoxLayout(resultListPanel, BoxLayout.Y_AXIS));
        resultListPanel.setOpaque(false);

        // 遍历所有分析结果，生成展示项
        for (int i = 0; i < analysisResults.size(); i++) {
            AnalysisResult result = analysisResults.get(i);
            resultListPanel.add(createResultItemPanel(i + 1, result));
            resultListPanel.add(Box.createVerticalStrut(15));
        }

        JScrollPane scrollPane = new JScrollPane(resultListPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "分析结果列表（总计：" + analysisResults.size() + "条）",
                0, 0, new Font("微软雅黑", Font.BOLD, 14), Color.DARK_GRAY
        ));

        // 底部按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnPanel.setOpaque(false);
        
        // 查看批次结论按钮
        JButton viewStatsBtn = new JButton("查看该批结论分析");
        viewStatsBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        viewStatsBtn.setBackground(PRIMARY_COLOR);
        viewStatsBtn.setForeground(Color.WHITE);
        viewStatsBtn.setPreferredSize(new Dimension(160, 35));
        viewStatsBtn.setBorderPainted(false);
        viewStatsBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewStatsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewBatchStatistics();
            }
        });
        
        // 关闭按钮
        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        closeBtn.setPreferredSize(new Dimension(100, 30));
        closeBtn.addActionListener(e -> dispose());

        btnPanel.add(viewStatsBtn);
        btnPanel.add(closeBtn);

        // 组装面板
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        getContentPane().add(mainPanel);
    }
    
    /**
     * 查看该批次的统计分析
     */
    private void viewBatchStatistics() {
        if (batchId == null || batchId.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "无法获取批次信息", 
                "提示", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 打开批次统计弹窗 - 使用修改后的 Result 弹窗
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Result resultDialog = new Result(parentFrame, batchId);
                resultDialog.setVisible(true);
            }
        });
    }

    /**
     * 创建单条结果展示面板
     */
    private JPanel createResultItemPanel(int index, AnalysisResult result) {
        JPanel itemPanel = new JPanel(new BorderLayout(10, 10));
        itemPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        // 1. 评论头部（序号+综合结果）
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        headerPanel.setOpaque(false);

        JLabel indexLabel = new JLabel("第" + index + "条评论");
        indexLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JLabel comprehensiveLabel = new JLabel("综合判定：" + 
                (result.getComprehensiveReal() == 1 ? "真实" : "虚假"));
        comprehensiveLabel.setForeground(result.getComprehensiveReal() == 1 ? REAL_COLOR : FAKE_COLOR);
        comprehensiveLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        headerPanel.add(indexLabel);
        headerPanel.add(Box.createHorizontalStrut(20));
        headerPanel.add(comprehensiveLabel);

        // 2. 评论内容+真实性
        JPanel commentPanel = new JPanel(new BorderLayout(5, 5));
        commentPanel.setOpaque(false);

        JLabel commentTitle = new JLabel("评论内容：");
        commentTitle.setFont(new Font("微软雅黑", Font.BOLD, 12));

        JTextArea commentContent = new JTextArea(result.getCommentContent());
        commentContent.setEditable(false);
        commentContent.setLineWrap(true);
        commentContent.setWrapStyleWord(true);
        commentContent.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        commentContent.setBackground(Color.WHITE);

        JLabel commentRealLabel = new JLabel("评论真实性：" + 
                (result.getCommentReal() == 1 ? "真实" : "虚假"));
        commentRealLabel.setForeground(result.getCommentReal() == 1 ? REAL_COLOR : FAKE_COLOR);
        commentRealLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JPanel commentFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        commentFooter.setOpaque(false);
        commentFooter.add(commentRealLabel);

        commentPanel.add(commentTitle, BorderLayout.WEST);
        commentPanel.add(new JScrollPane(commentContent), BorderLayout.CENTER);
        commentPanel.add(commentFooter, BorderLayout.SOUTH);

        // 3. 图片分析结果
        JPanel imagePanel = new JPanel(new BorderLayout(5, 5));
        imagePanel.setOpaque(false);
        imagePanel.setBorder(BorderFactory.createTitledBorder("图片分析结果"));

        JPanel imageListPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        imageListPanel.setOpaque(false);

        // 遍历图片分析结果
        for (AnalysisResult.ImageAnalysisResult imgResult : result.getImageResults()) {
            JPanel imgItemPanel = new JPanel(new BorderLayout(5, 5));
            imgItemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            imgItemPanel.setPreferredSize(new Dimension(150, 180));

            // 无图片时的展示
            if (imgResult.getImagePath().isEmpty() || imgResult.getImageReal() == -1) {
                JLabel noImageLabel = new JLabel("未上传图片", SwingConstants.CENTER);
                noImageLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                imgItemPanel.add(noImageLabel, BorderLayout.CENTER);
                
                JLabel reasonLabel = new JLabel("原因：" + imgResult.getReason(), SwingConstants.CENTER);
                reasonLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
                reasonLabel.setForeground(Color.GRAY);
                imgItemPanel.add(reasonLabel, BorderLayout.NORTH);
            } else {
            	// 原有图片预览逻辑
            	ImageIcon scaledIcon = ImageUtils.loadAndScaleImage(imgResult.getImagePath(), 140, 120);
            	JLabel imgLabel;
            	if (scaledIcon == null) {
            	    // 创建错误提示标签
            	    imgLabel = new JLabel("图片加载失败", SwingConstants.CENTER);
            	    imgLabel.setForeground(Color.RED);
            	    imgLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            	    imgLabel.setPreferredSize(new Dimension(140, 120));
            	    imgLabel.setBorder(BorderFactory.createLineBorder(Color.RED));
            	} else {
            	    imgLabel = new JLabel(scaledIcon, SwingConstants.CENTER);
            	}
            	imgLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                JLabel imgRealLabel = new JLabel(
                        imgResult.getImageReal() == 1 ? "真实" : "虚假", 
                        SwingConstants.CENTER
                );
                imgRealLabel.setForeground(imgResult.getImageReal() == 1 ? REAL_COLOR : FAKE_COLOR);
                
                JLabel reasonLabel = new JLabel("原因：" + imgResult.getReason(), SwingConstants.CENTER);
                reasonLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
                reasonLabel.setForeground(Color.GRAY);

                imgItemPanel.add(imgLabel, BorderLayout.CENTER);
                imgItemPanel.add(imgRealLabel, BorderLayout.SOUTH);
                imgItemPanel.add(reasonLabel, BorderLayout.NORTH);
            }

            imageListPanel.add(imgItemPanel);
        }

        JScrollPane imageScroll = new JScrollPane(imageListPanel);
        imageScroll.setPreferredSize(new Dimension(900, 200));
        imagePanel.add(imageScroll, BorderLayout.CENTER);

        // 组装单条结果面板
        itemPanel.add(headerPanel, BorderLayout.NORTH);
        itemPanel.add(commentPanel, BorderLayout.CENTER);
        itemPanel.add(imagePanel, BorderLayout.SOUTH);

        return itemPanel;
    }
}