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

import one.empty3.library.Representable;

import javax.swing.*;
import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class AdvanceEditTable<T> extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";
    private final Representable representable;
    private final HashMap<String, T> fields;

    public AdvanceEditTable(Window owner, Representable representable, HashMap<String, T> fields) {
        super(owner);
        this.representable = representable;
        this.fields = fields;
        initComponents();
    }

    private void table1MouseClicked(MouseEvent e) {
        if (e.getButton() == 1) {
            // Right Click
            popupMenuOptions.setVisible(true);
        }
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        label1 = new JLabel();
        scrollPane1 = new JScrollPane();
        table1 = new JTable();
        buttonBar = new JPanel();
        okButton = new JButton();
        cancelButton = new JButton();
        helpButton = new JButton();
        popupMenuOptions = new JPopupMenu();

        //======== this ========
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        //======== dialogPane ========
        {
            dialogPane.setLayout(new BorderLayout());
            dialogPane.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            //======== contentPanel ========
            {
                contentPanel.setLayout(new BorderLayout(5, 5));

                //---- label1 ----
                contentPanel.add(label1, BorderLayout.NORTH);

                //======== scrollPane1 ========
                {
                    //---- table1 ----
                    table1.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            table1MouseClicked(e);
                        }
                    });
                    scrollPane1.setViewportView(table1);
                }
                contentPanel.add(scrollPane1, BorderLayout.CENTER);
            }
            dialogPane.add(contentPanel, BorderLayout.CENTER);

            //======== buttonBar ========
            {
                buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT));
                buttonBar.add(okButton);
                buttonBar.add(cancelButton);
                buttonBar.add(helpButton);
            }
            dialogPane.add(buttonBar, BorderLayout.SOUTH);
        }
        contentPane.add(dialogPane, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "AdvanceEditTable.this.title", "Advanced Edit Table"));
        label1.setText(GuiI18nSettings.getString(bundle, "AdvanceEditTable.label1.text", "Object Properties"));
        okButton.setText(GuiI18nSettings.getString(bundle, "AdvanceEditTable.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "AdvanceEditTable.cancelButton.text", "Cancel"));
        helpButton.setText(GuiI18nSettings.getString(bundle, "AdvanceEditTable.helpButton.text", "Help"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel label1;
    private JScrollPane scrollPane1;
    private JTable table1;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton cancelButton;
    private JButton helpButton;
    private JPopupMenu popupMenuOptions;
}
