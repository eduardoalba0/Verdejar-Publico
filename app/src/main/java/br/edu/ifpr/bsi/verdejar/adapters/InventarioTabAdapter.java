package br.edu.ifpr.bsi.verdejar.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifpr.bsi.verdejar.controller.FragmentTabArvore;
import br.edu.ifpr.bsi.verdejar.controller.FragmentTabSolicitacoes;
import br.edu.ifpr.bsi.verdejar.controller.FragmentTabSolo;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Solo;

public class InventarioTabAdapter extends FragmentPagerAdapter {

    List<Arvore> arvores;
    List<Solo> solos;

    public InventarioTabAdapter(FragmentManager fm, List<Arvore> arvores, List<Solo> solos) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.arvores = arvores;
        this.solos = solos;

    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new FragmentTabArvore(arvores);
            case 1:
                return new FragmentTabSolo(solos);
        }
        return null;
    }

    @Override
    public int getCount() {
        return 2;
    }

}