package br.edu.ifpr.bsi.verdejar.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.ServicoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import butterknife.BindView;
import butterknife.ButterKnife;

public class ActivitySplash extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        ButterKnife.bind(this, this);
        startAnimation();
    }

    public void startAnimation() {
        Handler handler = new Handler();
        handler.postDelayed(this::verificarLogin, 700);
    }

    public void verificarLogin() {
        if (new FirebaseHelper(this).getUser() == null) {
            chamarActivity(ActivityLogin.class);
        } else
            chamarActivity(ActivityOverview.class);
    }

    public <T> void chamarActivity(Class<T> activity) {
        Intent intent = new Intent(ActivitySplash.this, activity);
        ActivityOptionsCompat options = ActivityOptionsCompat.
                makeSceneTransitionAnimation(ActivitySplash.this, img_app, "splash_transition");
        startActivity(intent, options.toBundle());
        finish();
    }

    private void insert() {
        Arvore arvore = new Arvore();
        arvore.setDescricao("Sinamão");
        arvore.setEspecie("Melia azedarach");
        arvore.setImagem("https://www.jardineiro.net/wp-content/uploads/2014/07/3461500739_c57af9a1e2_o.jpg");
        new ArvoreDAO(this).inserirAtualizar(arvore);
        arvore = new Arvore();
        arvore.setDescricao("Agave americana");
        arvore.setEspecie("Agave americana");
        arvore.setImagem("https://cibercactus.com/wp-content/uploads/2018/02/agave-americana.jpg.webp");
        new ArvoreDAO(this).inserirAtualizar(arvore);

        Solo solo = new Solo();
        solo.setDescricao("Argiloso");
        solo.setImagem("https://myfarm.com.br//wp-content/uploads/2020/09/solo-argiloso--1024x768.jpg");
        new SoloDAO(this).inserirAtualizar(solo);
        solo = new Solo();
        solo.setDescricao("Arenoso");
        solo.setImagem("https://beduka.com/blog/wp-content/uploads/2019/09/solo-arenoso.jpg");
        new SoloDAO(this).inserirAtualizar(solo);

        Servico servico = new Servico();
        servico.setDescricao("Poda");
        new ServicoDAO(this).inserirAtualizar(servico);
        servico = new Servico();
        servico.setDescricao("Plantio");
        new ServicoDAO(this).inserirAtualizar(servico);
        servico = new Servico();
        servico.setDescricao("Remoção");
        new ServicoDAO(this).inserirAtualizar(servico);
        servico = new Servico();
        servico.setDescricao("Adubação");
        new ServicoDAO(this).inserirAtualizar(servico);
        servico = new Servico();
        servico.setDescricao("Irrigação");
        new ServicoDAO(this).inserirAtualizar(servico);
    }

    @BindView(R.id.img_app)
    ImageView img_app;

    @BindView(R.id.view_root)
    View view_root;
}
