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

package one.empty3.library.core.testing.jvm;

import one.empty3.apps.gui.GuiI18nSettings;

import java.awt.*;
import java.util.ResourceBundle;
import javax.swing.*;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class TestObjetUI extends JFrame {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.jvm.Bundle";

    public TestObjetUI() {
        initComponents();
    }

    private void initComponents() {
        panel1 = new JPanel();

        //======== this ========
        setMaximumSize(new Dimension(0, 2147483647));
        setMinimumSize(new Dimension(400, 300));
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        //======== panel1 ========
        {
            panel1.setLayout(new BorderLayout());
        }
        contentPane.add(panel1, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "TestObjetUI.this.title", "Test Object UI"));
    }

    private JPanel panel1;
}
