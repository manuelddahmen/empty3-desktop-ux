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
 */

package one.empty3.apps.gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;

/**
 * Shared internationalization (i18n) and Settings menu helper for native Swing GUIs.
 * Provides multi-language ResourceBundle resolution, live language switching,
 * and a Settings menu with Language selection and Apache-2.0 license dialog.
 */
public final class GuiI18nSettings {

    public static final String LICENSE_NAME = "Apache-2.0";

    private static final List<LocaleOption> SUPPORTED_LOCALES = List.of(
            new LocaleOption(Locale.ENGLISH, "English (en)"),
            new LocaleOption(Locale.FRENCH, "Français (fr)"),
            new LocaleOption(Locale.GERMAN, "Deutsch (de)"),
            new LocaleOption(Locale.forLanguageTag("es"), "Español (es)"),
            new LocaleOption(Locale.forLanguageTag("nl"), "Nederlands (nl)")
    );

    private static final List<String> FALLBACK_BUNDLES = List.of(
            "one.empty3.apps.facedetect.Bundle",
            "one.empty3.library.core.testing.jvm.Bundle",
            "one.empty3.apps.gui.gui",
            "one.empty3.apps.opad.Bundle",
            "one.empty3.library.core.testing2.bundle"
    );

    private static Locale currentLocale = Locale.ENGLISH;
    private static final List<WeakReference<Runnable>> listeners = new ArrayList<>();

    private GuiI18nSettings() {
    }

    public static synchronized Locale getCurrentLocale() {
        return currentLocale;
    }

    public static synchronized void setCurrentLocale(Locale locale) {
        if (locale == null) {
            return;
        }
        currentLocale = locale;
        Locale.setDefault(locale);
        ResourceBundle.clearCache();
        notifyLanguageListeners();
    }

    public static synchronized void registerLanguageListener(Runnable listener) {
        if (listener == null) {
            return;
        }
        Iterator<WeakReference<Runnable>> it = listeners.iterator();
        while (it.hasNext()) {
            Runnable existing = it.next().get();
            if (existing == null) {
                it.remove();
            } else if (existing == listener) {
                return;
            }
        }
        listeners.add(new WeakReference<>(listener));
    }

    private static synchronized void notifyLanguageListeners() {
        List<Runnable> active = new ArrayList<>();
        Iterator<WeakReference<Runnable>> it = listeners.iterator();
        while (it.hasNext()) {
            Runnable r = it.next().get();
            if (r == null) {
                it.remove();
            } else {
                active.add(r);
            }
        }
        Runnable notifyTask = () -> {
            for (Runnable r : active) {
                try {
                    r.run();
                } catch (Exception ignored) {
                }
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            notifyTask.run();
        } else {
            SwingUtilities.invokeLater(notifyTask);
        }
    }

    /**
     * Resolves a ResourceBundle for the active locale with fallbacks for moved or legacy bundle names.
     */
    public static ResourceBundle getBundle(String baseName) {
        Locale locale = getCurrentLocale();
        List<String> candidates = new ArrayList<>();
        if (baseName != null && !baseName.isBlank()) {
            candidates.add(baseName);
            if ("gui".equals(baseName)) {
                candidates.add("one.empty3.apps.gui.gui");
            } else if ("one.empty3.library.core.testing.Bundle".equals(baseName)
                    || "one.empty3.apps.vecmesh.Bundle".equals(baseName)) {
                candidates.add("one.empty3.library.core.testing.jvm.Bundle");
                candidates.add("one.empty3.apps.facedetect.Bundle");
            } else if ("info.emptycanvas.apps.darz.Bundle".equals(baseName)) {
                candidates.add("one.empty3.apps.opad.Bundle");
            } else if ("one.empty3.library.core.testing2.Bundle".equals(baseName)) {
                candidates.add("one.empty3.library.core.testing2.bundle");
            }
        }
        for (String fb : FALLBACK_BUNDLES) {
            if (!candidates.contains(fb)) {
                candidates.add(fb);
            }
        }
        for (String candidate : candidates) {
            try {
                return ResourceBundle.getBundle(candidate, locale);
            } catch (MissingResourceException ignored) {
            }
        }
        return new ListResourceBundle() {
            @Override
            protected Object[][] getContents() {
                return new Object[0][0];
            }
        };
    }

    /**
     * Retrieves a localized string from a primary bundle (or fallback bundles), returning defaultValue if missing.
     */
    public static String getString(ResourceBundle bundle, String key, String defaultValue) {
        if (key == null) {
            return defaultValue != null ? defaultValue : "";
        }
        if (bundle != null) {
            try {
                if (bundle.containsKey(key)) {
                    return bundle.getString(key);
                }
            } catch (MissingResourceException ignored) {
            }
        }
        Locale locale = getCurrentLocale();
        for (String fb : FALLBACK_BUNDLES) {
            try {
                ResourceBundle b = ResourceBundle.getBundle(fb, locale);
                if (b.containsKey(key)) {
                    return b.getString(key);
                }
            } catch (MissingResourceException ignored) {
            }
        }
        return defaultValue != null ? defaultValue : key;
    }

    public static String getString(String bundleBaseName, String key, String defaultValue) {
        return getString(getBundle(bundleBaseName), key, defaultValue);
    }

    /**
     * Attaches the Settings menu (Language & Apache-2.0 License) to a JFrame and registers its i18n updater.
     */
    public static JMenu attachSettingsMenu(JFrame frame, Runnable i18nUpdater) {
        JMenuBar menuBar = frame.getJMenuBar();
        if (menuBar == null) {
            menuBar = new JMenuBar();
            frame.setJMenuBar(menuBar);
        }
        return attachSettingsMenuToBar(frame, menuBar, i18nUpdater);
    }

    /**
     * Attaches the Settings menu (Language & Apache-2.0 License) to a JDialog and registers its i18n updater.
     */
    public static JMenu attachSettingsMenu(JDialog dialog, Runnable i18nUpdater) {
        JMenuBar menuBar = dialog.getJMenuBar();
        if (menuBar == null) {
            menuBar = new JMenuBar();
            dialog.setJMenuBar(menuBar);
        }
        return attachSettingsMenuToBar(dialog, menuBar, i18nUpdater);
    }

    /**
     * Attaches the Settings menu to an existing JMenuBar and registers the component's i18n updater.
     */
    public static JMenu attachSettingsMenuToBar(Component parent, JMenuBar menuBar, Runnable i18nUpdater) {
        for (int i = 0; i < menuBar.getMenuCount(); i++) {
            JMenu existing = menuBar.getMenu(i);
            if (existing != null && "settingsMenu".equals(existing.getName())) {
                if (i18nUpdater != null) {
                    registerLanguageListener(i18nUpdater);
                }
                return existing;
            }
        }
        JMenu settingsMenu = createSettingsMenu(parent, i18nUpdater);
        menuBar.add(settingsMenu);
        return settingsMenu;
    }

    /**
     * Creates a Settings JMenu containing Language selection and License (Apache-2.0) info.
     */
    public static JMenu createSettingsMenu(Component parent, Runnable i18nUpdater) {
        JMenu settingsMenu = new JMenu();
        settingsMenu.setName("settingsMenu");

        JMenu languageMenu = new JMenu();
        languageMenu.setName("languageMenu");

        ButtonGroup langGroup = new ButtonGroup();
        Map<String, JRadioButtonMenuItem> langItems = new LinkedHashMap<>();

        for (LocaleOption option : SUPPORTED_LOCALES) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(option.displayName);
            item.setSelected(option.locale.getLanguage().equalsIgnoreCase(getCurrentLocale().getLanguage()));
            item.addActionListener(e -> setCurrentLocale(option.locale));
            langGroup.add(item);
            languageMenu.add(item);
            langItems.put(option.locale.getLanguage(), item);
        }

        JMenuItem licenseItem = new JMenuItem();
        licenseItem.setName("licenseMenuItem");
        licenseItem.addActionListener(e -> showLicenseDialog(parent));

        settingsMenu.add(languageMenu);
        settingsMenu.addSeparator();
        settingsMenu.add(licenseItem);

        Runnable menuUpdater = () -> {
            settingsMenu.setText(getLocalizedMenuLabel("settings"));
            languageMenu.setText(getLocalizedMenuLabel("language"));
            licenseItem.setText(getLocalizedMenuLabel("license") + ": " + LICENSE_NAME);
            String currentLang = getCurrentLocale().getLanguage();
            for (Map.Entry<String, JRadioButtonMenuItem> entry : langItems.entrySet()) {
                entry.getValue().setSelected(entry.getKey().equalsIgnoreCase(currentLang));
            }
            if (i18nUpdater != null) {
                i18nUpdater.run();
            }
            if (parent != null) {
                parent.revalidate();
                parent.repaint();
            }
        };

        // Keep strong reference on the JMenu client property so it is not GC'd while the menu exists
        settingsMenu.putClientProperty("i18nMenuUpdater", menuUpdater);
        registerLanguageListener(menuUpdater);
        menuUpdater.run();

        return settingsMenu;
    }

    public static void showLicenseDialog(Component parent) {
        Window owner = parent instanceof Window ? (Window) parent
                : (parent != null ? SwingUtilities.getWindowAncestor(parent) : null);
        String title = getLocalizedMenuLabel("license") + " - " + LICENSE_NAME;
        JDialog dialog;
        if (owner instanceof Frame) {
            dialog = new JDialog((Frame) owner, title, true);
        } else if (owner instanceof Dialog) {
            dialog = new JDialog((Dialog) owner, title, true);
        } else {
            dialog = new JDialog((Frame) null, title, true);
        }

        dialog.setLayout(new BorderLayout(8, 8));
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel headerLabel = new JLabel("Licensed under the Apache License, Version 2.0 (Apache-2.0)");
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 14f));
        content.add(headerLabel, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea(loadApacheLicenseText());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(640, 420));
        content.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        content.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static String loadApacheLicenseText() {
        for (String fileName : List.of("LICENSE-2.0.txt", "LICENSE")) {
            File file = new File(fileName);
            if (file.isFile() && file.canRead()) {
                try {
                    return Files.readString(file.toPath(), StandardCharsets.UTF_8);
                } catch (IOException ignored) {
                }
            }
            try (InputStream is = GuiI18nSettings.class.getResourceAsStream("/" + fileName)) {
                if (is != null) {
                    return new String(is.readAllBytes(), StandardCharsets.UTF_8);
                }
            } catch (IOException ignored) {
            }
        }
        return """
                Apache License
                Version 2.0, January 2004
                http://www.apache.org/licenses/

                Copyright 2026 Manuel Daniel Dahmen

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    http://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """;
    }

    private static String getLocalizedMenuLabel(String key) {
        String lang = getCurrentLocale().getLanguage().toLowerCase(Locale.ROOT);
        return switch (key) {
            case "settings" -> switch (lang) {
                case "fr" -> "Paramètres";
                case "de" -> "Einstellungen";
                case "es" -> "Ajustes";
                case "nl" -> "Instellingen";
                default -> "Settings";
            };
            case "language" -> switch (lang) {
                case "fr" -> "Langue";
                case "de" -> "Sprache";
                case "es" -> "Idioma";
                case "nl" -> "Taal";
                default -> "Language";
            };
            case "license" -> switch (lang) {
                case "fr" -> "Licence";
                case "de" -> "Lizenz";
                case "es" -> "Licencia";
                case "nl" -> "Licentie";
                default -> "License";
            };
            default -> key;
        };
    }

    private record LocaleOption(Locale locale, String displayName) {
    }
}
