package com.metrosoft.smart.emr.emrdroid.gt101.view;

import android.content.Context;
import android.support.constraint.ConstraintLayout;
import android.support.constraint.ConstraintSet;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import com.metrosoft.smart.emr.emrdroid.gt101.R;

public final class NrAdmAssFormLayout extends LinearLayout {
    private final ConstraintSet wideHeader = new ConstraintSet();
    private final ConstraintSet stackedHeader = new ConstraintSet();
    private final ConstraintSet wideAttribution = new ConstraintSet();
    private final ConstraintSet stackedAttribution = new ConstraintSet();
    private ConstraintLayout header;
    private ConstraintLayout attribution;
    private int minimumSideBySideWidth;
    private boolean stacked;

    public NrAdmAssFormLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        header = findViewById(R.id.nr_adm_ass_header);
        attribution = findViewById(R.id.nr_adm_ass_attribution);
        configureHeader();
        configureAttribution();
    }

    private void configureHeader() {
        int diagnosisInput = R.id.nr_adm_ass_txt_dx;
        int phoneLabel = R.id.nr_adm_ass_tel_label;
        int phoneInput = R.id.nr_adm_ass_txt_tel;
        ConstraintLayout.LayoutParams diagnosisParams =
                (ConstraintLayout.LayoutParams) findViewById(diagnosisInput).getLayoutParams();
        int phoneWidth = findViewById(phoneLabel).getLayoutParams().width;
        minimumSideBySideWidth = phoneWidth * 2 + diagnosisParams.leftMargin + diagnosisParams.rightMargin;

        wideHeader.clone(header);
        stackedHeader.clone(wideHeader);
        stackedHeader.connect(diagnosisInput, ConstraintSet.RIGHT, ConstraintSet.PARENT_ID,
                ConstraintSet.RIGHT, 0);
        stackedHeader.constrainWidth(phoneLabel, ConstraintSet.MATCH_CONSTRAINT);
        stackedHeader.connect(phoneLabel, ConstraintSet.LEFT, ConstraintSet.PARENT_ID,
                ConstraintSet.LEFT);
        stackedHeader.connect(phoneLabel, ConstraintSet.TOP, diagnosisInput, ConstraintSet.BOTTOM);
        stackedHeader.connect(phoneInput, ConstraintSet.TOP, phoneLabel, ConstraintSet.BOTTOM);
    }

    private void configureAttribution() {
        int providerInput = R.id.nr_adm_ass_txt_svc_nm;
        int authorLabel = R.id.nr_adm_ass_author_label;
        int authorId = R.id.nr_adm_ass_txt_empid;

        wideAttribution.clone(attribution);
        stackedAttribution.clone(wideAttribution);
        stackedAttribution.connect(providerInput, ConstraintSet.RIGHT, ConstraintSet.PARENT_ID,
                ConstraintSet.RIGHT);
        stackedAttribution.connect(authorLabel, ConstraintSet.LEFT, ConstraintSet.PARENT_ID,
                ConstraintSet.LEFT, 0);
        stackedAttribution.connect(authorId, ConstraintSet.TOP, providerInput, ConstraintSet.BOTTOM);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int contentWidth = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
        boolean shouldStack = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED
                && contentWidth < minimumSideBySideWidth;
        if (stacked != shouldStack) {
            stacked = shouldStack;
            (stacked ? stackedHeader : wideHeader).applyTo(header);
            (stacked ? stackedAttribution : wideAttribution).applyTo(attribution);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }
}
