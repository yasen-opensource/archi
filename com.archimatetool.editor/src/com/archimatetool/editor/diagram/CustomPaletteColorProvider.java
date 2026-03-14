/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package com.archimatetool.editor.diagram;

import java.util.HashMap;
import java.util.Map;

import org.eclipse.e4.ui.css.swt.theme.IThemeEngine;
import org.eclipse.gef.ui.palette.PaletteColorProvider;
import org.eclipse.swt.graphics.Color;
import org.eclipse.ui.internal.themes.ColorDefinition;
import org.eclipse.ui.internal.themes.IThemeRegistry;
import org.eclipse.ui.themes.IThemeManager;

import com.archimatetool.editor.ui.ThemeUtils;

/**
 * CustomPaletteColorProvider
 * 
 * @author Phillip Beauvoir
 */
@SuppressWarnings({"nls", "restriction"})
public class CustomPaletteColorProvider extends PaletteColorProvider {
    
    private static CustomPaletteColorProvider instance = new CustomPaletteColorProvider();

    public static CustomPaletteColorProvider getInstance() {
        return instance;
    }
    
    private IThemeEngine themeEngine = ThemeUtils.getThemeEngine();
    private IThemeRegistry themeRegistry = ThemeUtils.getThemeRegistry();
    private IThemeManager themeManager = ThemeUtils.getThemeManager();

    private Map<String, Color> cache = new HashMap<>();
    
    private CustomPaletteColorProvider() {}
    
    /**
     * Use this method rather than getColorFromColorRegistry()
     * because Eclipse also stores these theme colors in org.eclipse.ui.workbench.prefs and it can happen that dark theme values
     * are saved there and used when the actual theme is the light theme.
     */
    private Color getColorFromThemeRegistry(String id, Color defaultColor) {
        if(themeEngine != null) { 
            return cache.computeIfAbsent(id + themeEngine.getActiveTheme().getId(), key -> {
                ColorDefinition colorDef = themeRegistry.findColor(id);
                return colorDef != null && colorDef.getValue() != null ? new Color(colorDef.getValue()) : defaultColor;
            });
        }
        
        return defaultColor;
    }
    
    @SuppressWarnings("unused")
    private Color getColorFromColorRegistry(String id, Color defaultColor) {
        // Only if themes are enabled (themEngine is not null)
        return themeEngine != null && themeManager != null ? themeManager.getCurrentTheme().getColorRegistry().get(id) : defaultColor;
    }
    
    public Color getToolbarBackground() {
        return getColorFromThemeRegistry("org.eclipse.gef.PALETTE_TOOLBAR_BACKGROUND", super.getButton());
    }
    
    @Override
    public Color getListBackground() {
        return getColorFromThemeRegistry("org.eclipse.gef.PALETTE_BACKGROUND", super.getListBackground());
    }
}
