package view;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Shape;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;

import dao.AdminDao;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegisterFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField accountField;
    private JPasswordField pwdField;
    private JPasswordField confirmPwdField;
    private Image backgroundImg;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    RegisterFrame frame = new RegisterFrame();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public RegisterFrame() {
        // 加载背景图
        try {
            backgroundImg = new ImageIcon(getClass().getResource("/images/background.jpg")).getImage();
        } catch (Exception e) {
            backgroundImg = null;
        }

        // 窗口设置
        setTitle("电商虚假评论识别系统-注册");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        // 背景面板
        contentPane = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImg != null) {
                    g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(245, 248, 250));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // 标题
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 30));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(220, 30, 200, 40);
        contentPane.add(titleLabel);

        // 账号图标
        JLabel accountIconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/account.png"));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            accountIconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            accountIconLabel.setText("👤");
            accountIconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            accountIconLabel.setForeground(new Color(100, 100, 100));
        }
        accountIconLabel.setBounds(150, 100, 30, 40);
        accountIconLabel.setHorizontalAlignment(JLabel.CENTER);
        contentPane.add(accountIconLabel);

        // 账号输入框
        accountField = new JTextField("请输入账号") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(2.0f));
                if (hasFocus()) {
                    g2.setColor(new Color(0, 120, 255));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                g2.dispose();
            }

            @Override
            public boolean contains(int x, int y) {
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                return shape.contains(x, y);
            }
        };
        
        accountField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        accountField.setBounds(180, 100, 250, 42);
        accountField.setOpaque(false);
        accountField.setBackground(new Color(255, 255, 255, 240));
        accountField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        accountField.setForeground(Color.GRAY);
        
        accountField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (accountField.getText().equals("请输入账号")) {
                    accountField.setText("");
                    accountField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (accountField.getText().isEmpty()) {
                    accountField.setText("请输入账号");
                    accountField.setForeground(Color.GRAY);
                }
            }
        });
        contentPane.add(accountField);

        // 密码图标
        JLabel pwdIconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/pwd.png"));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            pwdIconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            pwdIconLabel.setText("🔒");
            pwdIconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            pwdIconLabel.setForeground(new Color(100, 100, 100));
        }
        pwdIconLabel.setBounds(150, 170, 30, 40);
        pwdIconLabel.setHorizontalAlignment(JLabel.CENTER);
        contentPane.add(pwdIconLabel);

        // 密码输入框
        pwdField = new JPasswordField("请输入密码") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(2.0f));
                if (hasFocus()) {
                    g2.setColor(new Color(0, 120, 255));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                g2.dispose();
            }

            @Override
            public boolean contains(int x, int y) {
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                return shape.contains(x, y);
            }
        };
        
        pwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        pwdField.setBounds(180, 170, 250, 42);
        pwdField.setOpaque(false);
        pwdField.setBackground(new Color(255, 255, 255, 240));
        pwdField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        pwdField.setForeground(Color.GRAY);
        pwdField.setEchoChar((char) 0);
        
        pwdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String pwd = new String(pwdField.getPassword());
                if (pwd.equals("请输入密码")) {
                    pwdField.setText("");
                    pwdField.setForeground(Color.BLACK);
                    pwdField.setEchoChar('•');
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                String pwd = new String(pwdField.getPassword());
                if (pwd.isEmpty()) {
                    pwdField.setEchoChar((char) 0);
                    pwdField.setText("请输入密码");
                    pwdField.setForeground(Color.GRAY);
                } else {
                    pwdField.setEchoChar('•');
                }
            }
        });
        contentPane.add(pwdField);

        // 确认密码图标
        JLabel confirmIconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/pwd.png"));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            confirmIconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            confirmIconLabel.setText("🔒");
            confirmIconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            confirmIconLabel.setForeground(new Color(100, 100, 100));
        }
        confirmIconLabel.setBounds(150, 240, 30, 40);
        confirmIconLabel.setHorizontalAlignment(JLabel.CENTER);
        contentPane.add(confirmIconLabel);

        // 确认密码输入框
        confirmPwdField = new JPasswordField("请再次输入密码") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(2.0f));
                if (hasFocus()) {
                    g2.setColor(new Color(0, 120, 255));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                g2.dispose();
            }

            @Override
            public boolean contains(int x, int y) {
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                return shape.contains(x, y);
            }
        };
        
        confirmPwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        confirmPwdField.setBounds(180, 240, 250, 42);
        confirmPwdField.setOpaque(false);
        confirmPwdField.setBackground(new Color(255, 255, 255, 240));
        confirmPwdField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        confirmPwdField.setForeground(Color.GRAY);
        confirmPwdField.setEchoChar((char) 0);
        
        confirmPwdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String pwd = new String(confirmPwdField.getPassword());
                if (pwd.equals("请再次输入密码")) {
                    confirmPwdField.setText("");
                    confirmPwdField.setForeground(Color.BLACK);
                    confirmPwdField.setEchoChar('•');
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                String pwd = new String(confirmPwdField.getPassword());
                if (pwd.isEmpty()) {
                    confirmPwdField.setEchoChar((char) 0);
                    confirmPwdField.setText("请再次输入密码");
                    confirmPwdField.setForeground(Color.GRAY);
                } else {
                    confirmPwdField.setEchoChar('•');
                }
            }
        });
        contentPane.add(confirmPwdField);

        // 注册按钮
        JButton registerBtn = new JButton("注册") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0, 90, 200));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(30, 144, 255));
                } else {
                    g2.setColor(new Color(0, 120, 255));
                }
                
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 13, 13);
                g2.dispose();
                super.paintComponent(g);
            }
            
            @Override
            protected void paintBorder(Graphics g) {}
        };
        
        registerBtn.setFont(new Font("微软雅黑", Font.BOLD, 18));
        registerBtn.setBounds(180, 320, 250, 45);
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doRegister();
            }
        });
        
        contentPane.add(registerBtn);

        // 返回登录
        JLabel backLabel = new JLabel("已有账号？返回登录");
        backLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        backLabel.setForeground(new Color(100, 100, 100));
        backLabel.setBounds(220, 380, 150, 20);
        backLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        backLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose(); // 关闭注册窗口
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                backLabel.setForeground(new Color(0, 120, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                backLabel.setForeground(new Color(100, 100, 100));
            }
        });
        contentPane.add(backLabel);
    }
    
    /**
     * 执行注册操作
     */
    private void doRegister() {
        String account = accountField.getText().trim();
        String password = new String(pwdField.getPassword()).trim();
        String confirmPwd = new String(confirmPwdField.getPassword()).trim();
        
        // 验证输入
        if (account.isEmpty() || account.equals("请输入账号")) {
            JOptionPane.showMessageDialog(this, "请输入账号", "提示", JOptionPane.WARNING_MESSAGE);
            accountField.requestFocus();
            return;
        }
        
        if (password.isEmpty() || password.equals("请输入密码")) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            pwdField.requestFocus();
            return;
        }
        
        if (confirmPwd.isEmpty() || confirmPwd.equals("请再次输入密码")) {
            JOptionPane.showMessageDialog(this, "请再次输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            confirmPwdField.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 调用新的方法
        AdminDao adminDao = new AdminDao();
        int result = adminDao.checkAndRegister(account, password);
        
        if (result == -1) {
            JOptionPane.showMessageDialog(this, 
                "用户名已存在，请使用其他用户名", 
                "注册失败", 
                JOptionPane.ERROR_MESSAGE);
        } else if (result == 1) {
            JOptionPane.showMessageDialog(this, 
                "注册成功！请登录", 
                "成功", 
                JOptionPane.INFORMATION_MESSAGE);
            dispose(); // 关闭注册窗口
        } else {
            JOptionPane.showMessageDialog(this, 
                "注册失败，请稍后重试", 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}