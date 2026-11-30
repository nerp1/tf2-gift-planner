# Video Overview
[![youtube thumbnail, a desktop with an image.](https://img.youtube.com/vi/amc8QlyxeJk/0.jpg)](https://www.youtube.com/watch?v=amc8QlyxeJk)


# TF2 Gift Planner
This program plans a TF2 gift given a budget. I made this project because giving people TF2 items as a gift is a very inconvenient process, having to check multiple items and their prices, what weapons to choose, etc. So I made this to make the process easier. I think that rewarding my friends for playing my favorite video game by giving them virtual items is a great thing. :D.

## How It Works
Based on budget, hat preference, class preference, it will find eligible items to plan a gift of TF2 items.

## Tech Stack
- **Language:** Java 25
- **Libraries:** Gson
- **External APIS:** TF WIKI (MediaWiki) API, Steam Web API, pricedb (TF2 live pricing API)

## Setup
`git clone https://github.com/nerp1/tf2-gift-planner`  
`cd tf2-gift-planner`  
`javac -cp "lib/*" -d out *.java`    
`java -cp "out;lib/*" Main`  

## Steam Properties
To access the automatic class detection, please create a file named steam.properties inside the config/ directory. Add your Steam Web API key to the file as so:  
`steam.api.key=YOUR_STEAM_API_KEY`.  
**DO NOT COMMIT YOUR STEAM API KEY!!!**

## Roadmap
- [x] Multiple weapon qualities
- [x] Hat images
- [x] Full Database
- [x] Live prices of items/keys
- [ ] Add sorting
- [ ] Add warpaints/strange hats/more to the database

## Author
Nate, https://github.com/nerp1
