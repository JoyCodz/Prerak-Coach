/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.utils.Connection;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;

/**
 *
 * @author Joy Santra
 */
public class DashBoardPanel extends javax.swing.JPanel {

    private JPanel chatListPanel;
    private JPanel chatContainer;

    /**
     * Creates new form ChatAreaPanel
     */
    public DashBoardPanel() {
        initComponents();
        textInput.setLineWrap(true);
        textInput.setWrapStyleWord(true);
        jScrollPane1.setHorizontalScrollBarPolicy(
                javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        JsonObject response = Connection.sendGet(Connection.baseUrl + "/users/profile");

        welcomeMessage.setText(
                "Welcome " + response.getAsJsonObject("data").get("name").getAsString()
        );

        // ---------------- CHAT LIST (LEFT) ----------------
        chatListPanel = new JPanel();
        chatListPanel.setLayout(new BoxLayout(chatListPanel, BoxLayout.Y_AXIS));
        chatListPanel.setBackground(new Color(45, 45, 45));
        chatHistoryPanel.setViewportView(chatListPanel);

        // ---------------- CHAT AREA (RIGHT) ----------------
        chatContainer = new JPanel();
        chatContainer.setLayout(new BoxLayout(chatContainer, BoxLayout.Y_AXIS));
        chatContainer.setBackground(new Color(20, 20, 20));
        chatAreaPane.setViewportView(chatContainer);

        // ---------------- LOAD CHATS ----------------
        JsonArray chats = response
                .getAsJsonObject("data")
                .getAsJsonArray("chats");

        chatListPanel.removeAll();

        if (chats == null || chats.size() == 0) {
            JButton blank = createChatButton("No Chats", "");
            blank.setEnabled(false);
            chatListPanel.add(blank);
        } else {
            for (int i = 0; i < chats.size(); i++) {
                JsonArray chat = chats.get(i).getAsJsonArray();
                String chatId = chat.get(0).getAsString();
                String chatTitle = chat.get(1).getAsString();
                JButton btn = createChatButton((i + 1) + ". " + chatTitle, chatId);
                chatListPanel.add(btn);
            }
        }

        chatListPanel.revalidate();
        chatListPanel.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        welcomeMessage = new javax.swing.JLabel();
        chatHistoryPanel = new javax.swing.JScrollPane();
        newChatBtn = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        sendBtn = new javax.swing.JButton();
        voiceBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        textInput = new javax.swing.JTextArea();
        chatAreaPane = new javax.swing.JScrollPane();

        setBackground(new java.awt.Color(20, 20, 20));

        jPanel2.setBackground(new java.awt.Color(45, 45, 45));

        welcomeMessage.setFont(new java.awt.Font("Cascadia Code", 1, 22)); // NOI18N
        welcomeMessage.setForeground(new java.awt.Color(0, 255, 204));
        welcomeMessage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        welcomeMessage.setText("Welcome");

        newChatBtn.setBackground(new java.awt.Color(153, 51, 255));
        newChatBtn.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        newChatBtn.setText("Create New Chat");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(welcomeMessage, javax.swing.GroupLayout.DEFAULT_SIZE, 310, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(chatHistoryPanel))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(newChatBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(welcomeMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(chatHistoryPanel, javax.swing.GroupLayout.DEFAULT_SIZE, 437, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(newChatBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        jPanel1.setBackground(new java.awt.Color(45, 45, 45));

        sendBtn.setFont(new java.awt.Font("Segoe UI Black", 0, 16)); // NOI18N
        sendBtn.setText("Send");
        sendBtn.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 51, 255), 1, true));

        voiceBtn.setFont(new java.awt.Font("Segoe UI Black", 0, 16)); // NOI18N
        voiceBtn.setText("Voice Chat");
        voiceBtn.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(153, 51, 255), 1, true));

        textInput.setBackground(new java.awt.Color(55, 55, 55));
        textInput.setColumns(20);
        textInput.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        textInput.setRows(3);
        textInput.setTabSize(4);
        textInput.setToolTipText("");
        textInput.setAutoscrolls(false);
        jScrollPane1.setViewportView(textInput);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(voiceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 605, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(sendBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(sendBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
                    .addComponent(voiceBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(chatAreaPane))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(chatAreaPane)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // ---------------- CHAT BUTTON ----------------
    private JButton createChatButton(String title, String chatId) {
        JButton button = new JButton(title);
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setBackground(null);
        button.setForeground(Color.WHITE);

        button.addActionListener(e -> {
            for (Component c : chatListPanel.getComponents()) {
                c.setBackground(null);
            }
            button.setBackground(new Color(60, 60, 60));

            chatContainer.removeAll();
            addMessage("Chat loaded: " + title, false);
        });

        return button;
    }

    // ---------------- MESSAGE BUBBLE ----------------
    private JPanel createMessageBubble(String text, boolean isUser) {

        JPanel row = new JPanel(
                new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT)
        );
        row.setOpaque(false);

        JLabel bubble = new JLabel(
                "<html><p style='width:300px'>" + text + "</p></html>"
        );
        bubble.setOpaque(true);
        bubble.setForeground(Color.WHITE);
        bubble.setBackground(isUser ? new Color(153, 51, 255) : new Color(60, 60, 60));
        bubble.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 15, 10, 15));

        row.add(bubble);
        return row;
    }

    // ---------------- ADD MESSAGE ----------------
    private void addMessage(String text, boolean isUser) {

        chatContainer.add(createMessageBubble(text, isUser));
        chatContainer.revalidate();
        chatContainer.repaint();

        JScrollBar bar = chatAreaPane.getVerticalScrollBar();
        bar.setValue(bar.getMaximum());
    }

    // ---------------- SEND BUTTON ----------------
    private void sendMessage() {

        String msg = textInput.getText().trim();
        if (msg.isEmpty()) {
            return;
        }

        addMessage(msg, true);
        addMessage("Assistant reply example.", false);

        textInput.setText("");
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane chatAreaPane;
    private javax.swing.JScrollPane chatHistoryPanel;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JButton newChatBtn;
    private javax.swing.JButton sendBtn;
    private javax.swing.JTextArea textInput;
    private javax.swing.JButton voiceBtn;
    private javax.swing.JLabel welcomeMessage;
    // End of variables declaration//GEN-END:variables
}
