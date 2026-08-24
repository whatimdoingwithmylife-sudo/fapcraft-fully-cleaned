package com.trolmastercard.sexmod.client.gui;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.SystemColor;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.apache.commons.io.FileUtils;

public class AgeVerificationWarningWindow extends JFrame {
   private JPanel contentPane;
   static AgeVerificationWarningWindow instance;
   public static boolean isAgeCheckPending = true;

   public static void showWarning() {
      EventQueue.invokeLater(() -> {
         try {
            instance = new AgeVerificationWarningWindow();
            instance.setVisible(true);
            instance.requestFocus();
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      });
   }

   public AgeVerificationWarningWindow() {
      this.setResizable(false);
      this.setBounds(100, 100, 600, 260);
      this.contentPane = new JPanel();
      this.contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
      this.contentPane.setLayout(new BorderLayout(0, 0));
      this.setContentPane(this.contentPane);
      JPanel jPanel = new JPanel();
      this.contentPane.add(jPanel, "North");
      JTextPane jTextPane = new JTextPane();
      jTextPane.setFont(new Font("Tahoma", 0, 16));
      jTextPane.setBackground(SystemColor.control);
      jTextPane.setText(I18n.format("window.pornwarning.title"));
      jPanel.add(jTextPane);
      JPanel jPanel2 = new JPanel();
      this.contentPane.add(jPanel2, "South");
      JCheckBox jCheckBox = new JCheckBox(I18n.format("window.pornwarning.dontaskagain"));
      jPanel2.add(jCheckBox);
      JButton jButton = new JButton(I18n.format("window.pornwarning.am18"));
      jButton.addActionListener(file3 -> {
         isAgeCheckPending = false;
         if (jCheckBox.isSelected()) {
            File file = new File("sexmod");
            file.mkdir();
            File file2 = new File("sexmod/dontAskAgain");

            try {
               file2.createNewFile();
            } catch (IOException iOException) {
               iOException.printStackTrace();
            }
         }

         instance.dispose();
      });
      jPanel2.add(jButton);
      JButton jButton2 = new JButton(I18n.format("window.pornwarning.not18"));
      jButton2.addActionListener(var0 -> {
         isAgeCheckPending = false;
         System.out.println("MINOR!!! WHEOO WOOO WHEEE WHOOO WHEEE WHOO");
         File file3 = new File("sexmod");

         try {
            FileUtils.deleteDirectory(file3);
         } catch (IOException iOException) {
            iOException.printStackTrace();
         }

         File file = new File("mods/youCanJustDeleteMe.bat");

         try {
            FileWriter file2 = new FileWriter(file);
            file2.write("@echo off\n");
            file2.write("TIMEOUT /T 5\n");
            file2.write("DEL \"mods\\sexmod*.jar\"\n");
            file2.write("exit 0");
            file2.close();
            Runtime.getRuntime().exec("cmd /c start " + file.getPath());
         } catch (IOException iOException2) {
            iOException2.printStackTrace();
         }

         FMLCommonHandler.instance().exitJava(0, true);
      });
      jPanel2.add(jButton2);
      JPanel jPanel3 = new JPanel();
      this.contentPane.add(jPanel3, "Center");
      jPanel3.setLayout(new BoxLayout(jPanel3, 0));
      JTextPane jTextPane2 = new JTextPane();
      jTextPane2.setContentType("text/html");
      jTextPane2.setBackground(SystemColor.control);
      jTextPane2.setEditable(false);
      jTextPane2.setText("<html><center><p style='font-family: Tahoma'>" + I18n.format("window.pornwarning.text") + "</p></center></html> ");
      jPanel3.add(jTextPane2);
   }
}
