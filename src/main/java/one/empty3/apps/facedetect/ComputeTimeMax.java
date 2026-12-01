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

package one.empty3.apps.facedetect;

import one.empty3.apps.gui.GuiI18nSettings;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author manue
 */
public class ComputeTimeMax extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.facedetect.Bundle";

    public ComputeTimeMax(Window owner) {
        super(owner);
        initComponents();
    }

    private void ok(ActionEvent e) {
        try {
            ((JFrameEditPolygonsMappings) (this.getParent())).setComputeMaxTime(Double.parseDouble(textField1.getText()));
            this.setVisible(false);
        } catch (RuntimeException ex) {
            Logger.getAnonymousLogger().log(Level.SEVERE, "Null or parse error (" + ex.getMessage() + ")");
        }
    }

    private void cancel(ActionEvent e) {
        this.setVisible(false);
    }

    private static GridBagConstraints gbc(int x, int y, int w, double wx) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = w;
        c.weightx = wx;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 6, 6);
        return c;
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        label1 = new JLabel();
        label2 = new JLabel();
        textField1 = new JTextField(10);
        buttonBar = new JPanel();
        okButton = new JButton();
        cancelButton = new JButton();

        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        dialogPane.setLayout(new BorderLayout());
        dialogPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        contentPanel.setLayout(new GridBagLayout());
        contentPanel.add(label1, gbc(0, 0, 2, 1.0));
        contentPanel.add(label2, gbc(0, 1, 1, 0.0));
        textField1.setText("1800");
        contentPanel.add(textField1, gbc(1, 1, 1, 1.0));
        dialogPane.add(contentPanel, BorderLayout.CENTER);

        buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        okButton.addActionListener(this::ok);
        buttonBar.add(okButton);
        cancelButton.addActionListener(this::cancel);
        buttonBar.add(cancelButton);
        dialogPane.add(buttonBar, BorderLayout.SOUTH);

        contentPane.add(dialogPane, BorderLayout.CENTER);

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "ComputeTimeMax.title", "Compute Time Maximum"));
        label1.setText(GuiI18nSettings.getString(bundle, "ComputeTimeMax.label1.text",
                "Compute time maximum (except texture and image rendering time)"));
        label2.setText(GuiI18nSettings.getString(bundle, "ComputeTimeMax.label2.text", "Time in seconds "));
        okButton.setText(GuiI18nSettings.getString(bundle, "ComputeTimeMax.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "ComputeTimeMax.cancelButton.text", "Cancel"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel label1;
    private JLabel label2;
    private JTextField textField1;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton cancelButton;
}
