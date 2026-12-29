# Video Game Store WebApp

- An application that allows customers to browse
  gaming products, manage their shopping carts, and complete purchases.

## Description of the Project

- The Video Game Store is an application that allows
  users to browse video games and gaming items, filter products,
  manage their shopping carts, update their profiles, and place orders.
  Admin can also create, update, and delete products and
  categories. The backend was developed using Java, Spring Boot, and
  MySQL. This project is my understanding of REST APIs,
  database, authentication, debugging, and unit testing.

## Features

- POST `/register` - Register a new user.
- POST `/login` - Authenticate a user and return a token.
- GET `/categories` - Get all categories.
- GET `/categories/{id}` - Get a category by ID.
- GET `/categories/{id}/products` - Get products by category.
- POST `/categories` - Create a new category (Admin only).
- PUT `/categories/{id}` - Update a category (Admin only).
- DELETE `/categories/{id}` - Delete a category (Admin only).
- GET `/cart` - Get the current user's shopping cart.
- POST `/cart/products/{productId}` - Add a product to the cart or increase its quantity.
- PUT `/cart/products/{productId}` - Update a product's quantity in the cart (Bonus).
- DELETE `/cart` - Clear the current user's shopping cart.
- GET `/profile` - Get the current user's profile.
- PUT `/profile` - Update the current user's profile.
- POST `/orders` - Convert the user's shopping cart into an order, save the purchased products, and clear the cart.

## User Stories

- As a user, I want to search product categories, and manage categories so that I can organize the store
- As a user, I want product searches and updates to work correctly so that I can see the product information is working
- As a user, I want to manage my shopping cart so that I can prepare products for purchase
- As a user, I want to manage my profile so that my personal information is accurate
- As a user, I want to check out the products in my shopping cart so that I can complete my purchase
- As a user, I want an Informational README so that I can understand the application's purpose, features, and how to run it

## Setup

### Prerequisites

- Java 17 (Amazon Corretto), the version used in class.
- IntelliJ IDEA Community Edition: <https://www.jetbrains.com/idea/download/>

### Running the application

1. Clone this repository, or download it as a zip and unzip it.
2. In IntelliJ: File > Open, pick the project folder (the one that holds `pom.xml`), press Open.
3. Wait for IntelliJ to finish indexing (progress bar at the bottom).
4. Open `src/main/java/com/pluralsight/YourMainClassName.java`. <!-- replace YourMainClassName with the class that has main -->
5. Right-click inside the file and choose Run 'YourMainClassName.main()'.

## Technologies Used

- Java 17
- IntelliJ IDEA
- MySQL
- Insomnia

## Demo

### Video Game Store Homepage
![Homepage](images/video-game-store-homepage-demo.gif)

### Product Search and Filtering
![Product Search](images/video-game-store-product-search-demo.gif)

### User Profile
![User Profile](images/video-game-store-profile-demo.gif)

### Shopping Cart
![Shopping Cart](images/video-game-store-shopping-cart-demo.gif)

### Checkout
![Checkout](images/video-game-store-checkout-demo.gif)


## A piece of code I am proud of

- I am proud of this piece of code because it brings my understanding of everything we learned for API. 
  It converts each shopping cart item into an order line item, saves the purchased products to the database, and 
  clears the shopping cart after the order is created. This helped me better understand how services, repositories, and 
  database work together.

```
for (ShoppingCartItem item : shoppingCart.getItems().values()) {

    OrderLineItem orderLineItem = new OrderLineItem();

    orderLineItem.setOrderId(savedOrder.getOrderId());
    orderLineItem.setProductId(item.getProductId());
    orderLineItem.setSalesPrice(item.getProduct().getPrice());
    orderLineItem.setQuantity(item.getQuantity());
    orderLineItem.setDiscount(item.getDiscountPercent());

    orderLineItemRepository.save(orderLineItem);
}
shoppingCartService.clearCart(userId);
return savedOrder;

```

## Future Work

- Clean up the code better and add more comments throughout the project
- Add a potato joke

## Resources

- Java YearUp Fall 2026 hub: <https://raymaroun.github.io/yearup-java-fall2026/>
- https://raymaroun.github.io/yearup-java-fall2026/week-12/index.html#09-two-proofs

## Author

- **Maalik McCutchen**

## Thanks

- Thank you to Raymond for being patient with us for the past 3 months of the boot camp and for providing us 
  with more than enough resources for our exercises, workshops, capstones, and study time.

- Thank you to Adrian for asking so many questions about your code. It has helped me test my own logic and think about 
  situations I might not have thought about.

- Thank you to Zion for asking for help when you're stuck. It helps me test my logic and work through problems together.
