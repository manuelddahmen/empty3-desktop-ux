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

package one.empty3.apps.facedetect.vecmesh;

import one.empty3.apps.gui.GuiI18nSettings;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;

/**
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class DimensionZBuffer extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.facedetect.Bundle";
    private int resX;
    private int resY;

    public DimensionZBuffer(Window owner) {
        super(owner);
        initComponents();
    }

    private void ok(ActionEvent e) {
        ((VecMeshEditorGui) (getOwner())).setResX(Integer.parseInt(this.textFieldX.getText()));
        ((VecMeshEditorGui) (getOwner())).setResY(Integer.parseInt(this.textFieldY.getText()));
        this.dispose();
    }

    private void cancel(ActionEvent e) {
        this.dispose();
    }

    private static GridBagConstraints gbc(int x, int y, double wx) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = wx;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 6, 6);
        return c;
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        label1 = new JLabel();
        textFieldX = new JTextField(10);
        label2 = new JLabel();
        textFieldY = new JTextField(10);
        buttonBar = new JPanel();
        okButton = new JButton();
        cancelButton = new JButton();

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        dialogPane.setLayout(new BorderLayout());
        dialogPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        contentPanel.setLayout(new GridBagLayout());
        contentPanel.add(label1, gbc(0, 0, 0.0));
        contentPanel.add(textFieldX, gbc(1, 0, 1.0));
        contentPanel.add(label2, gbc(0, 1, 0.0));
        contentPanel.add(textFieldY, gbc(1, 1, 1.0));
        dialogPane.add(contentPanel, BorderLayout.CENTER);

        buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        okButton.addActionListener(this::ok);
        buttonBar.add(okButton);
        cancelButton.addActionListener(this::cancel);
        buttonBar.add(cancelButton);
        dialogPane.add(buttonBar, BorderLayout.SOUTH);

        contentPane.add(dialogPane, BorderLayout.CENTER);

        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        textFieldX.setText(GuiI18nSettings.getString(bundle, "Dimension.textFieldX.text", "0"));
        textFieldY.setText(GuiI18nSettings.getString(bundle, "Dimension.textFieldY.text", "0"));

        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);
        initComponentsI18n();

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "Dimension.title", "Render Resolution"));
        label1.setText(GuiI18nSettings.getString(bundle, "Dimension.label1.text", "X (width)"));
        label2.setText(GuiI18nSettings.getString(bundle, "Dimension.label2.text", "Y (height)"));
        okButton.setText(GuiI18nSettings.getString(bundle, "Dimension.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "Dimension.cancelButton.text", "Cancel"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel label1;
    private JTextField textFieldX;
    private JLabel label2;
    private JTextField textFieldY;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton cancelButton;
}
