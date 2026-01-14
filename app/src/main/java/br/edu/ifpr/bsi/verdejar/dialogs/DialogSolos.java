package br.edu.ifpr.bsi.verdejar.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SoloAdapter;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import butterknife.BindView;
import butterknife.ButterKnife;

public class DialogSolos extends BottomSheetDialogFragment {

    private List<Solo> solos;

    public DialogSolos(List<Solo> solos) {
        super();
        this.solos = solos;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        WindowManager.LayoutParams windowParams = window.getAttributes();
        windowParams.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(windowParams);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_solos, container, false);
        ButterKnife.bind(this, view);
        initDialog();
        return view;
    }

    private void initDialog() {
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getActivity());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.SPACE_EVENLY);
        rv_solos.setLayoutManager(layoutManager);

        //new SoloDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> {
        //  List<Solo> solos = o.toObjects(Solo.class);
        rv_solos.setAdapter(new SoloAdapter(getActivity(), solos, DialogSolos.this));
        //});
    }

    @BindView(R.id.rv_solos)
    RecyclerView rv_solos;

    @BindView(R.id.tv_titulo)
    TextView tv_titulo;

    @BindView(R.id.tb_subtitulo)
    TextView tv_hintCategoria;

}
