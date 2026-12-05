package website.livingRoom.soliCatering;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.badge.BadgeDrawable;

import website.livingRoom.soliCatering.databinding.ActivityMainBinding;
import website.livingRoom.soliCatering.model.sharedPreferences.ConteurSharedPreferencesOA;
import website.livingRoom.soliCatering.view.conteur.ConteurHolder;
import website.livingRoom.soliCatering.viewModel.ConteurViewModel;

public class MainActivity extends AppCompatActivity {

    //FIELD
    //NOT STATIC: A STATIC BINDING KEEPS THE WHOLE VIEW TREE (AND THE ACTIVITY) ALIVE AFTER A ROTATION
    private ActivityMainBinding binding;
    private ConteurViewModel conteurViewModel;
    private NavController navController;
    private ConteurHolder conteurHolder;
    private BadgeDrawable badgeOrder;

    //beginning of life cycle
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupWithNavController(binding.navView, navController);
    }

    //activity is visible
    @Override
    protected void onStart() {
        //create conteur view with live model
        bindConteur();

        //specif at life cycle owner
        binding.includeConteur.setLifecycleOwner(this);

        //set the view model to the binding class
        binding.includeConteur.setViewModel(conteurViewModel);
        super.onStart();
    }

    private void bindConteur() {

        if (!ConteurSharedPreferencesOA.createConteur()){
            ConteurSharedPreferencesOA.createDefaultConteur();
        }
        conteurViewModel = new ViewModelProvider(this).get(ConteurViewModel.class);

        setupBadge();

        conteurHolder = new ConteurHolder(binding.includeConteur, navController, badgeOrder,conteurViewModel);
    }

    private void setupBadge() {

        badgeOrder = binding.navView.getOrCreateBadge(R.id.navigation_order);

        badgeOrder.setVisible(false);

        conteurViewModel.getBadgeOrderNumber().observe(this, number -> {
            if(number != 0){
                if (!badgeOrder.isVisible()) badgeOrder.setVisible(true);
                badgeOrder.setNumber(number);
            }
        });
    }

    //activity is accessible
    @Override
    protected void onResume() {
        //start to listen to destination and up date visibility of conteur
        conteurHolder.registerListenerForVisibility();
        super.onResume();
    }

    //activity is not any more accessible
    @Override
    protected void onPause() {
        //stop to listen to destination and up date visibility of conteur
        conteurHolder.unregisterListenerForVisibility();
        super.onPause();
    }

    //activity is not any more visible in foreground
    @Override
    protected void onStop() {
        super.onStop( );
    }

    //end of life cycle
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}