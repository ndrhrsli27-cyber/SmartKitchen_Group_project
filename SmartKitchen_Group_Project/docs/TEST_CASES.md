# Functional Test Cases

Fill in the Result column (Pass / Fail) while you test, and show a few of these in your video.

| ID | Feature | Steps | Expected result | Result |
|---|---|---|---|---|
| T01 | Login | Enter student01 / password123, click Log In | Dashboard opens | |
| T02 | Login (invalid) | Enter a wrong password | Error message, login screen stays open | |
| T03 | View items | Open My Items | All items listed with days left, colour-coded | |
| T04 | Search | Type "milk", click Search | Only Fresh Milk 1L is shown | |
| T05 | Search (no match) | Type "zzz", click Search | Empty list | |
| T06 | Show All | Click Show All | Full list returns | |
| T07 | Add item | Add Item, fill valid fields, Save | Item appears in the list | |
| T08 | Add (empty name) | Leave name empty, Save | Error "Item name is required." | |
| T09 | Add (bad date) | Expiry 31/02/2027, Save | Error about the date format | |
| T10 | Add (negative number) | Quantity -1, Save | Error about quantity | |
| T11 | Edit item | Select an item, Edit, change quantity, Save | List shows the new quantity and recalculated days left | |
| T12 | Edit (nothing selected) | Click Edit with no row selected | Message "Please select an item first." | |
| T13 | Soft delete | Select an item, Delete, confirm | Item disappears from the list; row still in database with is_deleted = 1 | |
| T14 | Expiry alerts | Open Expiry Alerts | Items grouped as Expired, within 3 days, within 7 days | |
| T15 | Dashboard warning | Look at the top banner | Lists expired items and items expiring within 3 days | |
| T16 | Recipe suggestions | Open Recipe Suggestions | Recipes ranked by number of expiring items used | |
| T17 | Recipe details | Select Chicken Fried Rice | Shows items used and "Brown Rice (in stock)" | |
| T18 | Throw away | Select Fresh Milk 1L, Mark as Thrown Away, confirm | RM 13.00 added to this month's waste; item removed | |
| T19 | Throw away (no stock) | Select Cooking Oil (qty 0), Mark as Thrown Away | Error: no stock left | |
| T20 | Waste chart | Open Analytics | Bar chart of RM wasted per month; "This month" total updates | |
| T21 | Shopping list | Open Analytics | Cooking Oil (buy 2) and Bread (buy 2) listed | |
| T22 | Export PDF | Click Export PDF, choose a file name | PDF created and opens with the same list | |
