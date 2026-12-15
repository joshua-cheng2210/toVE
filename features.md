# product description
- its a widget on an android phone - google pixel 8
- a short cut to see what time the next train is at the prospect park station to downtown saintpaul. 
- and then backtrack how much time to bike there fro my apartment
- have an notifcation too?

## UI
- gotta figure out what the ui is going to be
    - maybe a map?
    - prehaps i think a time line should suffice
- orange means cutting it close. red means impossible. green means youre running on time
🟢  leave by 8:31   (15+ min away — relax)
🟡  leave by 8:19   (under 5 min — start wrapping up)
🔴  LEAVE NOW       (leave-by is now; next train is the fallback)
- have a refresh button to refresh the timing

## implementation
- might not be a google map feature. - pull the train information from the website
- dont fetch the information 24/7.
    - only fetch between 4pm - 8pm sunday to monday to save battery?

# tech stack
- kotlin + jetpack glance
