package website.livingRoom.soliCatering.view.conteur;

import android.os.Bundle;
import android.view.View;

import androidx.navigation.NavController;
import androidx.navigation.NavDestination;

import com.google.android.material.badge.BadgeDrawable;

import website.livingRoom.soliCatering.R;
import website.livingRoom.soliCatering.databinding.FragmentConteurBinding;
import website.livingRoom.soliCatering.viewModel.ConteurViewModel;

public class ConteurHolder {
    //FIELD
    private final FragmentConteurBinding binding;
    private final NavController navController;
    private final BadgeDrawable badgeOrder;
    private final ConteurViewModel conteurViewModel;
    //KEEP ONE INSTANCE OF THE LISTENER: A NEW METHOD REFERENCE IS A NEW OBJECT, SO
    //removeOnDestinationChangedListener(this::onDestinationChanged) NEVER REMOVED ANYTHING
    //AND A NEW LISTENER WAS ADDED ON EVERY onResume
    private final NavController.OnDestinationChangedListener destinationChangedListener = this::onDestinationChanged;


    public ConteurHolder(FragmentConteurBinding binding, NavController navController, BadgeDrawable badgeOrder, ConteurViewModel conteurViewModel) {
        this.binding = binding;
        this.navController = navController;
        this.badgeOrder = badgeOrder;
        this.conteurViewModel = conteurViewModel;
    }

    public void registerListenerForVisibility() {

        //add on destination changer listener to navigation controller
        navController.addOnDestinationChangedListener(destinationChangedListener);
    }

    public void unregisterListenerForVisibility() {
        //remove on destination changer listener
        navController.removeOnDestinationChangedListener(destinationChangedListener);
    }

    //to listen  change of destination and update conteur visibility wen destination change
    private void onDestinationChanged(NavController controller, NavDestination destination, Bundle arguments) {
        switch (destination.getId()) {
            case R.id.navigation_menu:
            case R.id.navigation_categorie:
            case R.id.navigation_plat:
            case R.id.dialogPlat:
                updateConteurVisibility(View.VISIBLE);
                break;
            case R.id.navigation_panier:
                if (badgeOrder != null) {
                    badgeOrder.setVisible(false);
                    badgeOrder.clearNumber();
                    conteurViewModel.resetBadgeOrderNumber();
                }
                updateConteurVisibility(View.VISIBLE);
                break;
            default:
                updateConteurVisibility(View.GONE);
                break;
        }
    }

    //update conteur visibility
    private void updateConteurVisibility(int visible) {
        binding.constraintLayoutConteurCat.setVisibility(visible);
    }
}
