package com.ahmeteminsaglik.ws.business.abstracts.user;

import com.ahmeteminsaglik.ws.model.users.User;

import java.util.List;
import java.util.stream.Collectors;

public interface AdminDataFilter {


    default void hideAdminData(List<User> users) {
        List<User> filteredUsers = users.stream()
                .filter(user -> !user.getUsername().equalsIgnoreCase("aes"))
                .collect(Collectors.toList());

        users.clear();
        users.addAll(filteredUsers);
    }

    /**
     * Sadece gosterim icin admin'in gercek kullanici adini gizler. Sifre JSON'a hic yazilmadigi
     * icin (WRITE_ONLY) burada degistirilmez. Guncelleme yapilacaksa maskelenmemis kayit
     * kullanilmalidir: {@link UserService#findByIdWithoutMasking(long)}.
     */
    default void hideAdminData(User user) {
        if (user != null && user.getUsername().equalsIgnoreCase("aes")) {
            user.setUsername("Admin");
            user.setName("Admin");
        }
    }
}
