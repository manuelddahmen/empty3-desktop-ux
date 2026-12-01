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
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class FormFunctionGUI {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";

    public FormFunctionGUI() {
        initComponents();
    }

    private void initComponents() {
        FormFunctionGUI = new JFrame();

        //======== FormFunctionGUI ========
        {
            Container FormFunctionGUIContentPane = FormFunctionGUI.getContentPane();
            FormFunctionGUIContentPane.setLayout(new BorderLayout());
            initComponentsI18n();
            GuiI18nSettings.attachSettingsMenu(FormFunctionGUI, this::initComponentsI18n);
            FormFunctionGUI.pack();
            FormFunctionGUI.setLocationRelativeTo(FormFunctionGUI.getOwner());
        }
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        if (FormFunctionGUI != null) {
            FormFunctionGUI.setTitle(GuiI18nSettings.getString(bundle, "FormFunctionGUI.title", "Function GUI"));
        }
    }

    private JFrame FormFunctionGUI;
}
