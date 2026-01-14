package br.edu.ifpr.bsi.verdejar.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SoloAdapter;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentTabSolo extends Fragment {

    List<Solo> solos;

    public FragmentTabSolo(List<Solo> solos) {
        this.solos = solos;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solos, container, false);
        ButterKnife.bind(this, view);
        initRecyclerView();
        return view;
    }

    public void initRecyclerView() {
        rv_solos.setLayoutManager(new GridLayoutManager(getActivity(), 1, GridLayoutManager.VERTICAL, false));
        rv_solos.setAdapter(new SoloAdapter(getActivity(), solos, getChildFragmentManager()));
    }

    @BindView(R.id.rv_solos)
    RecyclerView rv_solos;
}
