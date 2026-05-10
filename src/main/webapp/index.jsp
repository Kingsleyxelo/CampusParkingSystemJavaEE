<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ page import="java.util.*" %>
    <!DOCTYPE html>
<html>
<head>
<title>Campus Parking</title>
<link rel="stylesheet" href="style.css">
</head>
<body>

<div class="header">
    <h1>Campus Parking Management</h1>
    <span>Available Spaces: ${available} / ${total}</span>
</div>

<div class="layout">

    <!-- LEFT SIDE: Forms -->
    <div class="sidebar">

        <h3>Add Vehicle</h3>
        <form method="post" action="parking">
            <input type="hidden" name="action" value="add">

                <label>Plate Number</label>
                <input type="text" name="plate" required>

                    <label>Owner Name</label>
                    <input type="text" name="owner" required>

                        <label>Vehicle Type</label>
                        <select name="type">
                            <option>Car</option>
                            <option>Motorcycle</option>
                            <option>Van</option>
                            <option>Truck</option>
                            <option>Bus</option>
                        </select>

                        <label>Slot</label>
                        <select name="slot">
                            <option>Staff</option>
                            <option>Students</option>
                            <option>Visitors</option>
                            <option>Disabled</option>
                        </select>

                        <button type="submit" class="btn-add">Add Vehicle</button>
                        <button type="reset"  class="btn-clear">Clear</button>
        </form>

        <hr>

            <h3>Remove Vehicle</h3>
            <p>Click a row in the table to fill the plate number, then click Remove.</p>
            <form method="post" action="parking">
                <input type="hidden" name="action" value="remove">
                    <label>Plate Number</label>
                    <input type="text" name="plate" id="removePlate" required>
                        <button type="submit" class="btn-remove">Remove Vehicle</button>
            </form>

    </div>

    <!-- RIGHT SIDE: Table -->
    <div class="main">
        <h3>Parked Vehicles</h3>
        <table>
            <thead>
            <tr>
                <th>Plate No.</th>
                <th>Owner</th>
                <th>Type</th>
                <th>Slot</th>
                <th>Status</th>
            </tr>
            </thead>
            <tbody>
            <%
            List<Map<String, String>> records =
            (List<Map<String, String>>) request.getAttribute("records");
            for (Map<String, String> r : records) {
                String status = r.get("status");
                %>
                <tr onclick="document.getElementById('removePlate').value='<%= r.get("plate") %>'">
                <td><%= r.get("plate")  %></td>
                <td><%= r.get("owner")  %></td>
                <td><%= r.get("type")   %></td>
                <td><%= r.get("slot")   %></td>
                <td><%= status %></td>
                </tr>
                <% } %>
            </tbody>
        </table>
    </div>

</div>

</body>
</html>