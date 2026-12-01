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

import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class Calculatrice extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";
    private final JTextField textField0;

    public Calculatrice(Window owner, JTextField text) {
        super(owner);
        initComponents();
        this.textField1.setText(text.getText());
        this.textField0 = text;
    }

    private void appendEventButtonActionPerformed(ActionEvent e) {
        boolean del = false;
        String buttonText = ((JButton) e.getSource()).getText();
        if (buttonText.equals("DELETE")) {
            del = true;
            buttonText = "";
        }
        if (textField1.getSelectedText() != null)
            textField1.replaceSelection(del ? "" : buttonText);
        else {
            int caretPosition = this.textField1.getCaretPosition();
            String substring1 = this.textField1.getText().substring(0, caretPosition);
            if (del && substring1.length() > 0)
                substring1 = substring1.substring(0, substring1.length() - 1);

            String substring2 = this.textField1.getText().substring(caretPosition);
            textField1.setText(substring1 + buttonText + substring2);
        }

    }

    private void okButtonActionPerformed(ActionEvent e) {
        textField0.setText(textField1.getText());

        this.dispose();
    }

    private void cancelButtonActionPerformed(ActionEvent e) {
        this.dispose();
    }

    private void buttonFunctionActionPerformed(ActionEvent e) {
        //TODO new MathFunction();
    }

    private void listFunctionMouseClicked(MouseEvent e) {
        this.textField1.setText(this.textField1.getText() + listFunction.getSelectedValue().toString());
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        textField1 = new JTextField();
        button2 = new JButton();
        button3 = new JButton();
        button1 = new JButton();
        button8 = new JButton();
        button7 = new JButton();
        button6 = new JButton();
        button9 = new JButton();
        button5 = new JButton();
        button4 = new JButton();
        button0 = new JButton();
        buttonPoint = new JButton();
        buttonDEL = new JButton();
        button13 = new JButton();
        button12 = new JButton();
        button11 = new JButton();
        button10 = new JButton();
        button14 = new JButton();
        button15 = new JButton();
        button16 = new JButton();
        button17 = new JButton();
        scrollPane1 = new JScrollPane();
        listFunction = new JList<>();
        buttonBar = new JPanel();
        okButton = new JButton();
        cancelButton = new JButton();
        helpButton = new JButton();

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
                contentPanel.add(textField1, BorderLayout.NORTH);

                JPanel keypadPanel = new JPanel(new GridLayout(6, 4, 4, 4));

                //---- button2 ----
                button2.setText("1");
                button2.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button2);

                //---- button3 ----
                button3.setText("2");
                button3.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button3);

                //---- button1 ----
                button1.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button1);

                //---- button13 ----
                button13.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button13);

                //---- button8 ----
                button8.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button8);

                //---- button7 ----
                button7.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button7);

                //---- button6 ----
                button6.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button6);

                //---- button12 ----
                button12.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button12);

                //---- button9 ----
                button9.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button9);

                //---- button5 ----
                button5.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button5);

                //---- button4 ----
                button4.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button4);

                //---- button11 ----
                button11.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button11);

                //---- button0 ----
                button0.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button0);

                //---- buttonPoint ----
                buttonPoint.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(buttonPoint);

                //---- buttonDEL ----
                buttonDEL.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(buttonDEL);

                //---- button10 ----
                button10.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button10);

                //---- button14 ----
                button14.setText("u");
                button14.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button14);

                //---- button15 ----
                button15.setText("v");
                button15.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button15);

                //---- button16 ----
                button16.setText("(");
                button16.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button16);

                //---- button17 ----
                button17.setText(")");
                button17.addActionListener(e -> appendEventButtonActionPerformed(e));
                keypadPanel.add(button17);

                contentPanel.add(keypadPanel, BorderLayout.CENTER);

                //======== scrollPane1 ========
                {
                    //---- listFunction ----
                    listFunction.setModel(new AbstractListModel<String>() {
                        String[] values = {
                                "sin",
                                "cos",
                                "tan",
                                "atan",
                                "**",
                                "log10",
                                "log",
                                "random"
                        };

                        @Override
                        public int getSize() {
                            return values.length;
                        }

                        @Override
                        public String getElementAt(int i) {
                            return values[i];
                        }
                    });
                    listFunction.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            listFunctionMouseClicked(e);
                        }
                    });
                    scrollPane1.setViewportView(listFunction);
                }
                contentPanel.add(scrollPane1, BorderLayout.SOUTH);
            }
            dialogPane.add(contentPanel, BorderLayout.CENTER);

            //======== buttonBar ========
            {
                buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT));

                //---- okButton ----
                okButton.addActionListener(e -> okButtonActionPerformed(e));
                buttonBar.add(okButton);

                //---- cancelButton ----
                cancelButton.addActionListener(e -> cancelButtonActionPerformed(e));
                buttonBar.add(cancelButton);

                //---- helpButton ----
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
        setTitle(GuiI18nSettings.getString(bundle, "Calculatrice.this.title", "Calculator"));
        button1.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button1.text", "3"));
        button8.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button8.text", "4"));
        button7.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button7.text", "5"));
        button6.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button6.text", "6"));
        button9.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button9.text", "7"));
        button5.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button5.text", "8"));
        button4.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button4.text", "9"));
        button0.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button0.text", "0"));
        buttonPoint.setText(GuiI18nSettings.getString(bundle, "Calculatrice.buttonPoint.text", "."));
        buttonDEL.setText(GuiI18nSettings.getString(bundle, "Calculatrice.buttonDEL.text", "DELETE"));
        button13.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button13.text", "+"));
        button12.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button12.text", "-"));
        button11.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button11.text", "*"));
        button10.setText(GuiI18nSettings.getString(bundle, "Calculatrice.button10.text", "/"));
        okButton.setText(GuiI18nSettings.getString(bundle, "Calculatrice.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "Calculatrice.cancelButton.text", "Cancel"));
        helpButton.setText(GuiI18nSettings.getString(bundle, "Calculatrice.helpButton.text", "Help"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JTextField textField1;
    private JButton button2;
    private JButton button3;
    private JButton button1;
    private JButton button8;
    private JButton button7;
    private JButton button6;
    private JButton button9;
    private JButton button5;
    private JButton button4;
    private JButton button0;
    private JButton buttonPoint;
    private JButton buttonDEL;
    private JButton button13;
    private JButton button12;
    private JButton button11;
    private JButton button10;
    private JButton button14;
    private JButton button15;
    private JButton button16;
    private JButton button17;
    private JScrollPane scrollPane1;
    private JList<String> listFunction;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton cancelButton;
    private JButton helpButton;
}
