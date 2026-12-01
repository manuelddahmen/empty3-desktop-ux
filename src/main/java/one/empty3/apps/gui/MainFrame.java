/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.apps.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class MainFrame extends JFrame {
    public MainFrame() {
        initComponents();
    }

    private void buttonObjectsWindowsActionPerformed(ActionEvent e) {
    }

    private void initComponents() {
        panel1 = new JPanel();
        scrollPane2 = new JScrollPane();
        list1 = new JList<>();
        button3 = new JButton();
        button1 = new JButton();
        button2 = new JButton();
        scrollPane1 = new JScrollPane();
        textArea1 = new JTextArea();

        //======== this ========
        Container contentPane = getContentPane();
        contentPane.setLayout(new GridBagLayout());

        //======== panel1 ========
        panel1.setLayout(new BorderLayout());
        contentPane.add(panel1, new GridBagConstraints(0, 0, 2, 1, 1.0, 0.5,
                GridBagConstraints.BOTH, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        //======== scrollPane2 ========
        scrollPane2.setViewportView(list1);
        contentPane.add(scrollPane2, new GridBagConstraints(0, 1, 1, 1, 0.7, 0.25,
                GridBagConstraints.BOTH, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        buttonPanel.add(button3);
        buttonPanel.add(button1);
        buttonPanel.add(button2);
        contentPane.add(buttonPanel, new GridBagConstraints(1, 1, 1, 1, 0.3, 0.0,
                GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

        //======== scrollPane1 ========
        scrollPane1.setViewportView(textArea1);
        contentPane.add(scrollPane1, new GridBagConstraints(0, 2, 2, 1, 1.0, 0.25,
                GridBagConstraints.BOTH, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        setTitle(GuiI18nSettings.getString(bundle, "MainFrame.this.title", "Main Frame"));
        button3.setText(GuiI18nSettings.getString(bundle, "button3.text", "Object window"));
        button1.setText(GuiI18nSettings.getString(bundle, "button1.text", "text"));
        button2.setText(GuiI18nSettings.getString(bundle, "button2.text", "text"));
    }

    private JPanel panel1;
    private JScrollPane scrollPane2;
    private JList<?> list1;
    private JButton button3;
    private JButton button1;
    private JButton button2;
    private JScrollPane scrollPane1;
    private JTextArea textArea1;
}
