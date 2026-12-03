package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.Shop;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ShopProfileForm {

    @NotBlank
    @Size(max = 160)
    private String name;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    public static ShopProfileForm from(Shop shop) {
        ShopProfileForm form = new ShopProfileForm();
        form.setName(shop.getName());
        form.setCity(shop.getCity());
        form.setState(shop.getState());
        return form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city == null ? null : city.trim();
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state == null ? null : state.trim();
    }
}
