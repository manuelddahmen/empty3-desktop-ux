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

package one.empty3.test.tests;

import one.empty3.apps.gui.GuiI18nSettings;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ResourceBundle;

/**
 * My class description missing
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class TimeLine extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.jvm.Bundle";

    public TimeLine() {
        initComponents();
    }

    private void initComponents() {
        scrollPane2 = new JScrollPane();
        scrollPane1 = new JScrollPane();
        table1 = new JTable();
        panel2 = new JPanel();
        panel1 = new JPanel();

        //======== this ========
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.add(scrollPane2, BorderLayout.SOUTH);

        //======== scrollPane1 ========
        {
            //---- table1 ----
            table1.setModel(new DefaultTableModel(
                new Object[][] {
                    {"TimeLine Keys", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {"", "", "", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {"", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                    {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                },
                new String[] {
                    null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null
                }
            ));
            scrollPane1.setViewportView(table1);
        }

        //======== panel2 ========
        {
            panel2.setLayout(new BorderLayout());

            //======== panel1 ========
            {
                panel1.setLayout(new BorderLayout());
            }
            panel2.add(panel1, BorderLayout.CENTER);
        }

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPane1, panel2);
        centerSplit.setResizeWeight(0.5);
        contentPane.add(centerSplit, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "TimeLine.this.title", "TimeLine"));
    }

    private JScrollPane scrollPane2;
    private JScrollPane scrollPane1;
    private JTable table1;
    private JPanel panel2;
    private JPanel panel1;
}
