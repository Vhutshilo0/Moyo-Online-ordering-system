/* MOYO OMS web UI. Plain JavaScript, no build step. */
(function () {
  "use strict";

  var page = document.getElementById("page");
  var flashBox = document.getElementById("flash");
  var refreshTimer = null;

  // ---------- helpers ----------

  function esc(value) {
    if (value === null || value === undefined) return "";
    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function api(method, path, body) {
    var options = { method: method, headers: { Accept: "application/json" } };
    if (body !== undefined) {
      options.headers["Content-Type"] = "application/json";
      options.body = JSON.stringify(body);
    }
    return fetch(path, options).then(function (res) {
      return res.text().then(function (text) {
        var data = null;
        try { data = text ? JSON.parse(text) : null; } catch (e) { data = text; }
        if (!res.ok) {
          var msg = (data && data.message) || (data && data.error) || ("Request failed (" + res.status + ")");
          throw new Error(msg);
        }
        return data;
      });
    });
  }

  function flash(kind, message) {
    flashBox.innerHTML = message ? '<div class="flash flash-' + kind + '">' + esc(message) + "</div>" : "";
  }

  function formatDate(iso) {
    if (!iso) return "";
    var d = new Date(iso);
    if (isNaN(d)) return esc(iso);
    var pad = function (n) { return (n < 10 ? "0" : "") + n; };
    return d.getFullYear() + "-" + pad(d.getMonth() + 1) + "-" + pad(d.getDate()) +
      " " + pad(d.getHours()) + ":" + pad(d.getMinutes());
  }

  function formatMoney(amount, currency) {
    var n = Number(amount);
    var text = isNaN(n) ? esc(amount) : n.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, " ");
    return esc(currency) + " " + text;
  }

  function statusTag(status) {
    var s = String(status || "").toUpperCase();
    var cls = s === "SENT" ? "tag-sent" : s === "PENDING" ? "tag-pending" : "tag-part";
    return '<span class="tag ' + cls + '">' + esc(s || "unknown") + "</span>";
  }

  function allocation(order) {
    var lines = order.orderLines || [];
    var done = lines.filter(function (l) { return l.vendor; }).length;
    var cls = lines.length === 0 ? "tag-part" : done === lines.length ? "tag-ok" : done === 0 ? "tag-bad" : "tag-part";
    var label = lines.length === 0 ? "No lines" : done === lines.length ? "Allocated" : done === 0 ? "Unallocated" : "Partial";
    return { done: done, total: lines.length, tag: '<span class="tag ' + cls + '">' + label + "</span>" };
  }

  function head(title, actionHtml) {
    return '<div class="page-head"><h1>' + esc(title) + "</h1>" + (actionHtml || "") + "</div>";
  }

  function vendorOptions(vendors, selected) {
    if (!vendors.length) return '<option value="">No vendors yet</option>';
    return vendors.map(function (v) {
      return '<option value="' + v.id + '"' + (String(v.id) === String(selected) ? " selected" : "") + ">" + esc(v.name) + "</option>";
    }).join("");
  }

  function failed(err) {
    page.innerHTML = '<div class="flash flash-err">Could not load this page: ' + esc(err.message) + "</div>";
  }

  // ---------- Orders ----------

  function renderOrders() {
    Promise.all([api("GET", "/api/orders"), api("GET", "/api/vendors"), api("GET", "/api/inventory"), api("GET", "/api/outbox")])
      .then(function (r) {
        var orders = r[0], vendors = r[1], stock = r[2], events = r[3];
        var pending = events.filter(function (e) { return e.status === "PENDING"; }).length;
        var unallocatedLines = 0;
        orders.forEach(function (o) {
          (o.orderLines || []).forEach(function (l) { if (!l.vendor) unallocatedLines++; });
        });

        var html = head("Orders", '<a class="btn" href="#new-order">New order</a>');

        if (!vendors.length || !stock.length || !orders.length) {
          html += '<div class="steps"><h2>Getting started</h2><ol>' +
            '<li class="' + (vendors.length ? "done" : "") + '"><a href="#vendors">Add a vendor</a></li>' +
            '<li class="' + (stock.length ? "done" : "") + '"><a href="#stock">Give the vendor some stock</a>, e.g. product PROD-1</li>' +
            '<li class="' + (orders.length ? "done" : "") + '"><a href="#new-order">Place an order</a> for that product</li>' +
            "</ol></div>";
        }

        html += '<div class="stats">' +
          '<div class="stat"><b>' + orders.length + "</b><span>Orders</span></div>" +
          '<div class="stat"><b>' + unallocatedLines + "</b><span>Unallocated lines</span></div>" +
          '<div class="stat"><b>' + vendors.length + "</b><span>Vendors</span></div>" +
          '<div class="stat"><b>' + pending + "</b><span>Events waiting for Kafka</span></div>" +
          "</div>";

        if (!orders.length) {
          html += '<div class="empty">No orders yet. <a href="#new-order">Place the first one.</a></div>';
          page.innerHTML = html;
          return;
        }

        html += '<p class="muted">Click an order to see its lines.</p>' +
          '<table class="grid"><thead><tr>' +
          '<th>Order</th><th>Reference</th><th>Placed</th><th>Status</th><th class="num">Lines</th><th>Allocation</th>' +
          "</tr></thead><tbody>";

        orders.forEach(function (o) {
          var a = allocation(o);
          html += '<tr class="clickable" data-toggle="' + o.id + '">' +
            "<td><b>#" + o.id + "</b></td>" +
            '<td class="mono" title="' + esc(o.externalOrderId) + '">' + esc(String(o.externalOrderId || "").slice(0, 8)) + "</td>" +
            "<td>" + formatDate(o.createdAt) + "</td>" +
            "<td>" + statusTag(o.status) + "</td>" +
            '<td class="num">' + a.total + "</td>" +
            "<td>" + a.tag + ' <span class="muted">' + a.done + " of " + a.total + "</span></td>" +
            "</tr>" +
            '<tr class="detail" id="detail-' + o.id + '" hidden><td colspan="6">' + orderLinesTable(o) + "</td></tr>";
        });

        html += "</tbody></table>";
        page.innerHTML = html;

        page.querySelectorAll("[data-toggle]").forEach(function (row) {
          row.addEventListener("click", function () {
            var detail = document.getElementById("detail-" + row.getAttribute("data-toggle"));
            detail.hidden = !detail.hidden;
          });
        });
      })
      .catch(failed);
  }

  function orderLinesTable(order) {
    var lines = order.orderLines || [];
    if (!lines.length) return '<p class="muted">This order has no lines.</p>';
    return '<table class="grid"><thead><tr><th>Product</th><th class="num">Qty</th><th>Vendor</th><th>Note</th></tr></thead><tbody>' +
      lines.map(function (l) {
        return "<tr>" +
          '<td class="mono">' + esc(l.productCode) + "</td>" +
          '<td class="num">' + esc(l.quantity) + "</td>" +
          "<td>" + (l.vendor ? esc(l.vendor.name) : '<span class="tag tag-bad">None</span>') + "</td>" +
          '<td class="muted">' + esc(l.allocationNote) + "</td>" +
          "</tr>";
      }).join("") +
      "</tbody></table>";
  }

  // ---------- New order ----------

  function renderNewOrder() {
    api("GET", "/api/inventory").then(function (stock) {
      var codes = {};
      stock.forEach(function (s) { codes[s.productCode] = (codes[s.productCode] || 0) + s.quantity; });

      var html = head("New order") +
        '<p class="intro">Each line is allocated to the first vendor with enough stock, and that stock is reduced. ' +
        'You can type a full code such as <span class="mono">PROD-1</span> or the short form <span class="mono">P1</span>.</p>' +
        '<form id="order-form" class="form-box">' +
        '<table class="lines"><thead><tr><th>Product code</th><th>Quantity</th><th></th></tr></thead>' +
        '<tbody id="line-rows"></tbody></table>' +
        '<datalist id="product-codes">' +
        Object.keys(codes).map(function (c) {
          return '<option value="' + esc(c) + '">' + codes[c] + " in stock</option>";
        }).join("") +
        "</datalist>" +
        '<p><button type="button" class="btn btn-plain" id="add-line">Add another line</button></p>' +
        '<button type="submit" class="btn">Place order</button>' +
        "</form>" +
        '<div id="order-result"></div>';

      page.innerHTML = html;

      var rows = document.getElementById("line-rows");

      function addLine() {
        var tr = document.createElement("tr");
        tr.innerHTML =
          '<td><input class="w-md mono" name="productCode" list="product-codes" required placeholder="PROD-1"></td>' +
          '<td><input class="w-sm" name="quantity" type="number" min="1" value="1" required></td>' +
          '<td><button type="button" class="btn-link">Remove</button></td>';
        tr.querySelector(".btn-link").addEventListener("click", function () {
          if (rows.children.length > 1) tr.remove();
        });
        rows.appendChild(tr);
        tr.querySelector("input").focus();
      }

      addLine();
      document.getElementById("add-line").addEventListener("click", addLine);

      document.getElementById("order-form").addEventListener("submit", function (ev) {
        ev.preventDefault();
        var items = Array.prototype.map.call(rows.children, function (tr) {
          return {
            productCode: tr.querySelector('[name="productCode"]').value.trim(),
            quantity: parseInt(tr.querySelector('[name="quantity"]').value, 10)
          };
        });
        var button = ev.target.querySelector('button[type="submit"]');
        button.disabled = true;

        // The service generates its own reference; the API still requires one in the request.
        var reference = "web-" + Date.now();
        api("POST", "/api/order-events", { externalOrderId: reference, items: items })
          .then(function (order) {
            var a = allocation(order);
            flash(a.done === a.total ? "ok" : "info",
              "Order #" + order.id + " placed. " + a.done + " of " + a.total + " line(s) allocated.");
            document.getElementById("order-result").innerHTML =
              "<h2>Order #" + order.id + " " + a.tag + "</h2>" + orderLinesTable(order) +
              '<p><a href="#orders">Back to all orders</a></p>';
            rows.innerHTML = "";
            addLine();
          })
          .catch(function (err) { flash("err", err.message); })
          .then(function () { button.disabled = false; });
      });
    }).catch(failed);
  }

  // ---------- Stock ----------

  function renderStock() {
    Promise.all([api("GET", "/api/inventory"), api("GET", "/api/vendors")]).then(function (r) {
      var stock = r[0], vendors = r[1];
      var html = head("Stock") +
        '<form id="stock-form" class="form-box"><h2>Set stock level</h2>' +
        '<div class="fields">' +
        '<div class="field"><label for="s-vendor">Vendor</label><select id="s-vendor" required>' + vendorOptions(vendors) + "</select></div>" +
        '<div class="field"><label for="s-code">Product code</label><input id="s-code" class="w-md mono" required placeholder="PROD-1"></div>' +
        '<div class="field"><label for="s-qty">Quantity</label><input id="s-qty" class="w-sm" type="number" min="0" required></div>' +
        '<div class="field"><button type="submit" class="btn">Save</button></div>' +
        "</div>" +
        '<p class="muted" style="margin:10px 0 0">This sets the quantity for that vendor and product; it does not add to it.</p>' +
        "</form>";

      if (!vendors.length) {
        html = head("Stock") + '<div class="flash flash-info">Add a vendor first, then come back to give it stock.</div>' +
          '<p><a class="btn" href="#vendors">Go to vendors</a></p>';
        page.innerHTML = html;
        return;
      }

      if (!stock.length) {
        html += '<div class="empty">No stock recorded yet.</div>';
      } else {
        html += '<table class="grid"><thead><tr><th>Product</th><th>Vendor</th><th class="num">Quantity</th></tr></thead><tbody>' +
          stock.map(function (s) {
            return "<tr>" +
              '<td class="mono">' + esc(s.productCode) + "</td>" +
              "<td>" + esc(s.vendor && s.vendor.name) + "</td>" +
              '<td class="num">' + (s.quantity === 0 ? '<span class="tag tag-bad">Out</span>' : "<b>" + s.quantity + "</b>") + "</td>" +
              "</tr>";
          }).join("") +
          "</tbody></table>";
      }
      page.innerHTML = html;

      document.getElementById("stock-form").addEventListener("submit", function (ev) {
        ev.preventDefault();
        var vendorId = document.getElementById("s-vendor").value;
        api("POST", "/api/vendors/" + vendorId + "/inventory", {
          productCode: document.getElementById("s-code").value.trim(),
          quantity: parseInt(document.getElementById("s-qty").value, 10)
        }).then(function (inv) {
          flash("ok", "Stock saved: " + inv.productCode + " = " + inv.quantity + ".");
          renderStock();
        }).catch(function (err) { flash("err", err.message); });
      });
    }).catch(failed);
  }

  // ---------- Prices ----------

  function renderPrices() {
    Promise.all([api("GET", "/api/prices"), api("GET", "/api/vendors")]).then(function (r) {
      var prices = r[0], vendors = r[1];

      if (!vendors.length) {
        page.innerHTML = head("Prices") + '<div class="flash flash-info">Add a vendor first, then come back to set prices.</div>' +
          '<p><a class="btn" href="#vendors">Go to vendors</a></p>';
        return;
      }

      var html = head("Prices") +
        '<form id="price-form" class="form-box"><h2>Set a price</h2>' +
        '<div class="fields">' +
        '<div class="field"><label for="p-vendor">Vendor</label><select id="p-vendor" required>' + vendorOptions(vendors) + "</select></div>" +
        '<div class="field"><label for="p-code">Product code</label><input id="p-code" class="w-md mono" required placeholder="PROD-1"></div>' +
        '<div class="field"><label for="p-price">Unit price</label><input id="p-price" class="w-sm" type="number" min="0" step="0.01" required></div>' +
        '<div class="field"><label for="p-cur">Currency</label><input id="p-cur" class="w-sm" maxlength="8" value="ZAR" required></div>' +
        '<div class="field"><button type="submit" class="btn">Save</button></div>' +
        "</div></form>";

      if (!prices.length) {
        html += '<div class="empty">No prices set yet.</div>';
      } else {
        html += '<table class="grid"><thead><tr><th>Product</th><th>Vendor</th><th class="num">Unit price</th></tr></thead><tbody>' +
          prices.map(function (p) {
            return "<tr>" +
              '<td class="mono">' + esc(p.productCode) + "</td>" +
              "<td>" + esc(p.vendor && p.vendor.name) + "</td>" +
              '<td class="num"><b>' + formatMoney(p.unitPrice, p.currency) + "</b></td>" +
              "</tr>";
          }).join("") +
          "</tbody></table>";
      }
      page.innerHTML = html;

      document.getElementById("price-form").addEventListener("submit", function (ev) {
        ev.preventDefault();
        var vendorId = document.getElementById("p-vendor").value;
        api("POST", "/api/vendors/" + vendorId + "/prices", {
          productCode: document.getElementById("p-code").value.trim(),
          unitPrice: document.getElementById("p-price").value,
          currency: document.getElementById("p-cur").value.trim().toUpperCase()
        }).then(function (p) {
          flash("ok", "Price saved: " + p.productCode + " at " + p.currency + " " + Number(p.unitPrice).toFixed(2) + ".");
          renderPrices();
        }).catch(function (err) { flash("err", err.message); });
      });
    }).catch(failed);
  }

  // ---------- Vendors ----------

  function renderVendors() {
    api("GET", "/api/vendors").then(function (vendors) {
      var html = head("Vendors") +
        '<form id="vendor-form" class="form-box"><h2>Add a vendor</h2>' +
        '<div class="fields">' +
        '<div class="field"><label for="v-name">Name</label><input id="v-name" class="w-lg" required placeholder="e.g. Cape Supplies"></div>' +
        '<div class="field"><button type="submit" class="btn">Add vendor</button></div>' +
        "</div></form>";

      if (!vendors.length) {
        html += '<div class="empty">No vendors yet.</div>';
      } else {
        html += '<table class="grid"><thead><tr><th style="width:80px">ID</th><th>Name</th></tr></thead><tbody>' +
          vendors.map(function (v) {
            return "<tr><td>" + v.id + "</td><td><b>" + esc(v.name) + "</b></td></tr>";
          }).join("") +
          "</tbody></table>";
      }
      page.innerHTML = html;

      document.getElementById("vendor-form").addEventListener("submit", function (ev) {
        ev.preventDefault();
        var name = document.getElementById("v-name").value.trim();
        api("POST", "/api/vendors", { name: name }).then(function (v) {
          flash("ok", "Vendor “" + v.name + "” added.");
          renderVendors();
        }).catch(function (err) {
          flash("err", /duplicate/i.test(err.message) ? "A vendor called “" + name + "” already exists." : err.message);
        });
      });
    }).catch(failed);
  }

  // ---------- Outbox ----------

  var lastOutbox = null;

  function renderOutbox() {
    api("GET", "/api/outbox").then(function (events) {
      // Only redraw when something changed, so clicks and open payloads are not disturbed.
      var snapshot = JSON.stringify(events);
      if (snapshot === lastOutbox && page.querySelector("[data-outbox]")) return;
      lastOutbox = snapshot;

      var html = '<div data-outbox></div>' + head("Event outbox", '<span class="muted">Refreshes every 5 seconds</span>') +
        '<p class="intro">Every new order writes an event here first. A background job sends pending events to Kafka ' +
        '(topic <span class="mono">order-events</span>) and marks them sent. If Kafka is down they wait here until it is back.</p>';

      if (!events.length) {
        html += '<div class="empty">No events yet. They appear when orders are placed.</div>';
      } else {
        html += '<table class="grid"><thead><tr><th>Event</th><th>Type</th><th>Order</th><th>Created</th><th>Status</th><th></th></tr></thead><tbody>' +
          events.map(function (e) {
            var pretty;
            try { pretty = JSON.stringify(JSON.parse(e.payload), null, 2); } catch (x) { pretty = e.payload; }
            return "<tr>" +
              "<td>" + e.id + "</td>" +
              '<td class="mono">' + esc(e.eventType) + "</td>" +
              "<td>#" + esc(e.aggregateId) + "</td>" +
              "<td>" + formatDate(e.createdAt) + "</td>" +
              "<td>" + statusTag(e.status) + "</td>" +
              '<td><button type="button" class="btn-link" data-payload="' + e.id + '">Payload</button></td>' +
              "</tr>" +
              '<tr class="detail" id="payload-' + e.id + '" hidden><td colspan="6"><pre class="payload">' + esc(pretty) + "</pre></td></tr>";
          }).join("") +
          "</tbody></table>";
      }

      // Keep any open payloads open across refreshes.
      var open = Array.prototype.map.call(page.querySelectorAll('tr[id^="payload-"]:not([hidden])'), function (r) { return r.id; });
      page.innerHTML = html;
      open.forEach(function (id) { var r = document.getElementById(id); if (r) r.hidden = false; });

      page.querySelectorAll("[data-payload]").forEach(function (b) {
        b.addEventListener("click", function () {
          var row = document.getElementById("payload-" + b.getAttribute("data-payload"));
          row.hidden = !row.hidden;
        });
      });
    }).catch(failed);
  }

  // ---------- router ----------

  var routes = {
    "orders": renderOrders,
    "new-order": renderNewOrder,
    "stock": renderStock,
    "prices": renderPrices,
    "vendors": renderVendors,
    "outbox": renderOutbox
  };

  function route() {
    var name = (location.hash || "#orders").slice(1);
    if (!routes[name]) name = "orders";

    if (refreshTimer) { clearInterval(refreshTimer); refreshTimer = null; }
    flash();

    document.querySelectorAll("#tabs a").forEach(function (a) {
      a.classList.toggle("active", a.getAttribute("data-route") === name);
    });

    routes[name]();
    if (name === "outbox") refreshTimer = setInterval(renderOutbox, 5000);
  }

  window.addEventListener("hashchange", route);
  route();
})();
