package com.dloi.bulkterminal.integration.jei;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.constants.VanillaTypes;

import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEItemKey;

/** Read the entire bookmark list on every click; never mutate or cache JEI bookmarks. */
final class JeiBookmarkReader {
    private JeiBookmarkReader() {
    }

    static List<ItemStack> read(IJeiRuntime runtime) throws ReflectiveOperationException {
        Object overlay = runtime.getBookmarkOverlay();
        Object bookmarkList = field(overlay, "bookmarkList");
        // Read the full bookmark model without mapping it to display elements.
        Object value = field(bookmarkList, "bookmarksList");
        if (!(value instanceof List<?> bookmarks)) {
            throw new ReflectiveOperationException("JEI bookmarksList did not return a list");
        }

        var seen = new LinkedHashSet<AEItemKey>();
        var items = new ArrayList<ItemStack>();
        for (Object bookmark : bookmarks) {
            Object type = invoke(bookmark, "getType");
            if (!(type instanceof Enum<?> bookmarkType)) {
                throw new ReflectiveOperationException("JEI bookmark type is not an enum");
            }
            if (!"INGREDIENT".equals(bookmarkType.name())) {
                continue;
            }
            Object raw = invoke(bookmark, "getIngredient");
            if (!(raw instanceof ITypedIngredient<?> typed)) {
                throw new ReflectiveOperationException("JEI bookmark has no typed ingredient");
            }
            if (!VanillaTypes.ITEM_STACK.equals(typed.getType())) {
                continue;
            }
            if (!(typed.getIngredient() instanceof ItemStack stack)) {
                throw new ReflectiveOperationException("JEI item bookmark is not an ItemStack");
            }
            if (!stack.isEmpty()) {
                ItemStack copy = stack.copyWithCount(1);
                AEItemKey key = AEItemKey.of(copy);
                if (key == null) {
                    throw new ReflectiveOperationException("Cannot represent JEI item bookmark");
                }
                if (seen.add(key)) {
                    items.add(copy);
                }
            }
        }
        return List.copyOf(items);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        if (target == null) {
            throw new ReflectiveOperationException("Missing JEI object for field " + name);
        }
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                Object value = field.get(target);
                if (value == null) {
                    throw new ReflectiveOperationException("Null JEI field " + name);
                }
                return value;
            } catch (NoSuchFieldException ignored) {
                // JEI implementation classes may inherit the relevant field.
            }
        }
        throw new NoSuchFieldException(target.getClass().getName() + "." + name);
    }

    private static Object invoke(Object target, String name) throws ReflectiveOperationException {
        if (target == null) {
            throw new ReflectiveOperationException("Missing JEI object for method " + name);
        }
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name);
                // A public method on a non-public JEI implementation still needs accessibility.
                method.setAccessible(true);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // Try the next class before falling back to inherited interface methods.
            }
        }
        Method method = target.getClass().getMethod(name);
        method.setAccessible(true);
        return method.invoke(target);
    }
}
