# Auto-Extract Debug Instructions

## Issue
User sees "✓ Hash data extracted successfully!" but fields on Manual Entry tab are not populated.

## Enhanced Debugging

I've added comprehensive console logging to help diagnose the issue.

### Test Steps

1. **Open Browser Console**
   - Press F12
   - Click "Console" tab
   - Keep it open during testing

2. **Navigate to DeleteCertificate**
   ```
   https://57.180.58.162:8443/steve/manager/operations/v1.6/security/DeleteCertificate
   ```

3. **Use Auto-Extract**
   - Click "Auto-Extract from Certificate" tab
   - Paste a PEM certificate
   - Click "Extract Hash Data"

4. **Watch Console Output**

You should see detailed logs like this:

```javascript
Hash data received: {hashAlgorithm: "SHA256", issuerNameHash: "abc123...", ...}
hashAlgorithm: SHA256
issuerNameHash: abc123456789...
issuerKeyHash: def456789012...
serialNumber: 1A2B3C...

Found elements: {algo: 1, issuerName: 1, issuerKey: 1, serial: 1}

Values set. Checking...
Algo field value: SHA_256
IssuerName field value: abc123456789...
IssuerKey field value: def456789012...
Serial field value: 1A2B3C...
```

### What to Look For

#### ✅ SUCCESS (All fields populated)
```
Found elements: {algo: 1, issuerName: 1, issuerKey: 1, serial: 1}
Algo field value: SHA_256
IssuerName field value: [long hex string]
IssuerKey field value: [long hex string]
Serial field value: [hex string]
```

**Manual Entry tab should show:**
- Hash Algorithm: SHA-256 (selected)
- Issuer Name Hash: [populated with hex]
- Issuer Key Hash: [populated with hex]
- Serial Number: [populated with hex]

#### ❌ PROBLEM 1: Elements Not Found
```
Found elements: {algo: 0, issuerName: 0, issuerKey: 0, serial: 0}
```

**Cause:** jQuery selectors not matching the form field IDs  
**Solution:** Check if form field IDs match

#### ❌ PROBLEM 2: Data Not Returned
```
Hash data received: null
or
Hash data received: undefined
or
Hash data received: {error: "..."}
```

**Cause:** Server-side extraction failed  
**Solution:** Check server logs for Java exceptions

#### ❌ PROBLEM 3: Tab Not Switching
If you stay on "Auto-Extract" tab after clicking Extract

**Cause:** Tab switch JavaScript not working  
**Solution:** Check if `$('#manualTab').click()` triggers tab change

#### ❌ PROBLEM 4: Data Received But Fields Empty
```
Found elements: {algo: 1, issuerName: 1, issuerKey: 1, serial: 1}
Algo field value: 
IssuerName field value: 
IssuerKey field value: 
Serial field value: 
```

**Cause:** Form field binding issue (Spring form tags might be blocking JavaScript updates)  
**Solution:** Need to modify JSP to use regular HTML inputs instead of `form:input`

### Changes Made

**File:** `/opt/steve/src/main/resources/webapp/WEB-INF/views/op16/security/DeleteCertificate.jsp`

**Enhanced the AJAX success handler to:**
1. Switch to Manual Entry tab FIRST (before populating)
2. Wait 300ms for tab animation to complete
3. Find all form elements and log if found
4. Set values
5. Verify values were set correctly
6. Log everything to console

**Key improvement:**
```javascript
// Switch tab FIRST
$('#manualTab').click();

// THEN populate after delay
setTimeout(function() {
    // Set values
    $('#hashAlgorithm').val('SHA_256');
    $('#issuerNameHash').val(data.issuerNameHash);
    // etc...
}, 300);
```

### Possible Root Causes

#### 1. Spring Form Tags Blocking Updates
Spring's `<form:input>` tags might be bound to the model and resisting JavaScript updates.

**Test:** Check if fields are read-only or disabled.

**Fix if needed:** Replace with regular HTML inputs:
```jsp
<!-- Instead of: -->
<form:input path="issuerNameHash" id="issuerNameHash" />

<!-- Use: -->
<input type="text" name="issuerNameHash" id="issuerNameHash" />
```

#### 2. Tab Switch Timing
If tab switch animation takes time, fields might not be visible when JavaScript tries to populate them.

**Already fixed:** Added 300ms delay after tab switch.

#### 3. Field IDs Don't Match
JavaScript uses `$('#issuerNameHash')` but field might have different ID.

**How to check:** In browser console, type:
```javascript
$('#issuerNameHash').length
// Should return: 1
```

#### 4. Values Being Overwritten
Form might be resetting after JavaScript populates it.

**How to check:** Look at console logs - if "Values set" shows correct values but fields are empty, something is clearing them.

### Test Certificate

Use this test certificate:

```
-----BEGIN CERTIFICATE-----
MIID3TCCAsWgAwIBAgIUKwXp1e2gIZmKN7bvgU3+1TnJC7AwDQYJKoZIhvcNAQEL
BQAwfjELMAkGA1UEBhMCVVMxCzAJBgNVBAgMAkNBMRYwFAYDVQQHDA1TYW4gRnJh
bmNpc2NvMQ0wCwYDVQQKDARUZXN0MQ0wCwYDVQQLDARUZXN0MQ0wCwYDVQQDDAR0
ZXN0MR0wGwYJKoZIhvcNAQkBFg50ZXN0QGV4YW1wbGUuY29tMB4XDTI1MDEwMTAw
MDAwMFoXDTI2MDEwMTAwMDAwMFowfjELMAkGA1UEBhMCVVMxCzAJBgNVBAgMAkNB
MRYwFAYDVQQHDA1TYW4gRnJhbmNpc2NvMQ0wCwYDVQQKDARUZXN0MQ0wCwYDVQQL
DARUZXN0MQ0wCwYDVQQDDARUZXN0MR0wGwYJKoZIhvcNAQkBFg50ZXN0QGV4YW1w
bGUuY29tMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAq7BAxYCtLhQ1
RrWr9XMvvKLToE1m1ZdxZnOhCqmQi+i4TpUxN5tL7VxZQkEy9M5Z0RkPQN7Hd7EM
5zzP8h8lHPqVY3PJj8WF7hB7M9XqnE6KXF8VlA9WqL7qWl6zYmHMsVL8N2QxEn1s
H8jHd2h9mN6kVqH5rL9lZp5hF8qWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZ
p5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1d
M6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5
hFqWnL3hWqK4jQIDAQABo1MwUTAdBgNVHQ4EFgQU7j5Zj3qXq5fGl1hN2k6mF9lZ
p5gwHwYDVR0jBBgwFoAU7j5Zj3qXq5fGl1hN2k6mF9lZp5gwDwYDVR0TAQH/BAUw
AwEB/zANBgkqhkiG9w0BAQsFAAOCAQEAYq7HXqL9N5hF8qWnL3hWqK4jR7KxH1dM
6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5h
FqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6l
L9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFq
WnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9
h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFqWn
L3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3
qY4hN2k6mF9lZp5hFqWnL3hWqK4jR7KxH1dM6lL9h3qY4hN2k6mF9lZp5g==
-----END CERTIFICATE-----
```

### Next Steps

1. **Try the auto-extract with enhanced debugging**
2. **Share the console output** from your browser's F12 console
3. Based on the logs, I can:
   - Identify exactly where the process is failing
   - Provide a targeted fix
   - Modify the JSP if needed (e.g., switch from `form:input` to regular inputs)

### Quick Console Commands

Open browser console (F12) and try these manually:

```javascript
// Check if elements exist
console.log('Hash algo:', $('#hashAlgorithm').length);
console.log('Issuer name:', $('#issuerNameHash').length);
console.log('Issuer key:', $('#issuerKeyHash').length);
console.log('Serial:', $('#serialNumber').length);

// Try to set values manually
$('#hashAlgorithm').val('SHA_256');
$('#issuerNameHash').val('TEST123');
console.log('After manual set:', $('#issuerNameHash').val());

// Check if fields are disabled/readonly
console.log('Disabled?', $('#issuerNameHash').prop('disabled'));
console.log('Readonly?', $('#issuerNameHash').prop('readonly'));
```

---

**Server has been restarted with enhanced debugging. Please test again and share the console output!**
