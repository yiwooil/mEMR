package com.metrosoft.smart.emr.emrdroid.gt101.view;

import android.content.Context;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public final class WrappingRow extends ViewGroup {
    private final int gap;

    public WrappingRow(Context context, AttributeSet attrs) {
        super(context, attrs);
        gap = Math.round(8 * getResources().getDisplayMetrics().density);
    }

    @Override
    protected LayoutParams generateDefaultLayoutParams() {
        return new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int remainingWidth = width;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int childWidth = child.getLayoutParams().width;
            if (childWidth == LayoutParams.MATCH_PARENT) {
                // Fill the current line if the child fits at its minimum width.
                int minimumWidth = Math.max(1, ViewCompat.getMinimumWidth(child));
                childWidth = remainingWidth >= minimumWidth ? remainingWidth : width;
            }
            childWidth = Math.min(childWidth, width);
            child.measure(getChildMeasureSpec(widthMeasureSpec, 0, childWidth),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            if (child.getMeasuredWidth() > remainingWidth) {
                remainingWidth = width;
            }
            remainingWidth -= child.getMeasuredWidth() + gap;
        }
        setMeasuredDimension(width, resolveSize(arrangeChildren(width, false), heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        arrangeChildren(right - left, true);
    }

    private int arrangeChildren(int width, boolean layout) {
        int x = 0;
        int y = 0;
        int rowHeight = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int childWidth = child.getMeasuredWidth();
            int childHeight = child.getMeasuredHeight();
            if (x > 0 && x + childWidth > width) {
                x = 0;
                y += rowHeight;
                rowHeight = 0;
            }
            if (layout) {
                child.layout(x, y, x + childWidth, y + childHeight);
            }
            x += childWidth + gap;
            rowHeight = Math.max(rowHeight, childHeight);
        }
        return y + rowHeight;
    }
}
