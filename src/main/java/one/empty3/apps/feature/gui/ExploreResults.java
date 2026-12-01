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

package one.empty3.apps.feature.gui;

import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import java.io.File;
import java.util.ResourceBundle;

public class ExploreResults extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.jvm.Bundle";
    File directory;

    public ExploreResults(File directory) {
        this.directory = directory;
        initComponents();
    }

    private void tree2MouseClicked(MouseEvent e) {
    }

    private void initComponents() {
        scrollPane3 = new JScrollPane();
        tree2 = new JTree();
        panel2 = new JPanel();
        label2 = new JLabel();
        comboBox1 = new JComboBox();
        button6 = new JButton();
        scrollPane2 = new JScrollPane();
        table1 = new JTable();
        panel3 = new JPanel();
        button8 = new JButton();
        button7 = new JButton();
        panel1 = new JPanel();
        button9 = new JButton();
        button1 = new JButton();
        button2 = new JButton();
        button3 = new JButton();

        //======== this ========
        Container contentPane = getContentPane();
        contentPane.setLayout(new GridBagLayout());

        //======== scrollPane3 ========
        {
            //---- tree2 ----
            tree2.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    tree2MouseClicked(e);
                }
            });
            scrollPane3.setViewportView(tree2);
        }
        contentPane.add(scrollPane3, new GridBagConstraints(0, 0, 1, 1, 1.0, 1.0,
                GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        //======== panel2 ========
        {
            panel2.setLayout(new GridBagLayout());

            //---- label2 ----
            panel2.add(label2, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));
            panel2.add(comboBox1, new GridBagConstraints(1, 0, 1, 1, 1.0, 0.0,
                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

            //---- button6 ----
            panel2.add(button6, new GridBagConstraints(2, 0, 1, 1, 0.0, 0.0,
                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

            //======== scrollPane2 ========
            {
                scrollPane2.setViewportView(table1);
            }
            panel2.add(scrollPane2, new GridBagConstraints(0, 1, 2, 1, 1.0, 1.0,
                    GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

            //======== panel3 ========
            {
                panel3.setLayout(new GridLayout(2, 1, 2, 2));
                panel3.add(button8);
                panel3.add(button7);
            }
            panel2.add(panel3, new GridBagConstraints(2, 1, 1, 1, 0.0, 0.0,
                    GridBagConstraints.NORTH, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));
        }
        contentPane.add(panel2, new GridBagConstraints(1, 0, 1, 1, 1.0, 1.0,
                GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        //======== panel1 ========
        {
            panel1.setLayout(new BorderLayout());
        }
        contentPane.add(panel1, new GridBagConstraints(3, 0, 1, 1, 1.0, 1.0,
                GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

        //---- button9 ----
        contentPane.add(button9, new GridBagConstraints(1, 1, 1, 1, 0.0, 0.0,
                GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

        JPanel navButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 2));
        navButtonsPanel.add(button1);
        navButtonsPanel.add(button2);
        navButtonsPanel.add(button3);
        contentPane.add(navButtonsPanel, new GridBagConstraints(3, 1, 1, 1, 0.0, 0.0,
                GridBagConstraints.EAST, GridBagConstraints.NONE, new Insets(4, 4, 4, 4), 0, 0));

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());

        if (directory != null) {
            tree2.setModel(new FileSystemViewModel(directory));
        }
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "ExploreResults.this.title", "Explore Results"));
        label2.setText(GuiI18nSettings.getString(bundle, "ExploreResults.label2.text", "Filter"));
        button6.setText(GuiI18nSettings.getString(bundle, "ExploreResults.button6.text", "Add"));
        button8.setText(GuiI18nSettings.getString(bundle, "ExploreResults.button8.text", "Edit"));
        button7.setText(GuiI18nSettings.getString(bundle, "ExploreResults.button7.text", "Delete"));
        button9.setText(GuiI18nSettings.getString(bundle, "ExploreResults.button9.text", "Apply"));
        button1.setText("<<<");
        button2.setText("^^^");
        button3.setText(">>>");
    }

    private JScrollPane scrollPane3;
    private JTree tree2;
    private JPanel panel2;
    private JLabel label2;
    private JComboBox comboBox1;
    private JButton button6;
    private JScrollPane scrollPane2;
    private JTable table1;
    private JPanel panel3;
    private JButton button8;
    private JButton button7;
    private JPanel panel1;
    private JButton button9;
    private JButton button1;
    private JButton button2;
    private JButton button3;

    public static void main(String[] args) {
        ExploreResults results = new ExploreResults(new File("."));
        results.setVisible(true);
    }
}
