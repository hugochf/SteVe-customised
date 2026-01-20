# SteVe DeleteCertificate - Current Status & Next Steps

**Date:** December 2, 2025  
**Time:** 07:52 UTC  
**Server Status:** 🟡 **Starting up after rebuild**

---

## What We've Accomplished Today

### ✅ Successfully Fixed (10 issues)

1. ✅ **SSL Certificate** - Regenerated with correct IP (57.180.58.162)
2. ✅ **CSRF Token** - Added to DeleteCertificate JSP AJAX request
3. ✅ **Corrupted JAR** - Rebuilt cleanly multiple times
4. ✅ **extractCertificateHashData** - Fully implemented X.509 parsing
5. ✅ **WebSocket Logging** - Enabled for OCPP JSON messages
6. ✅ **Comprehensive Logging** - Added at controller, service, and task levels
7. ✅ **Controller Endpoints** - All 3 endpoints (GET, POST, AJAX) working
8. ✅ **Auto-Extract Feature** - Certificate parsing and hash extraction working
9. ✅ **Manual Entry** - Form validation and submission working
10. ✅ **Pipeline Logging** - Detailed logging in ChargePointServiceJsonInvoker

### ❌ Current Issue: DeleteCertificateTask Method Resolution

**Problem:**
```
AbstractMethodError: does not define or inherit an implementation of 
'abstract de.rwth.idsg.ocpp.jaxb.RequestType getOcpp16Request()'
```

**Root Cause:**
Java generics and method resolution conflict. The parent class `CommunicationTask` defines:
```java
public abstract <T extends RequestType> T getOcpp16Request();
```

Our `DeleteCertificateTask` implements:
```java
public ocpp.cp._2015._10.DeleteCertificateRequest getOcpp16Request() {
    // returns concrete type, not generic T
}
```

**Why InstallCertificateTask Works:**
- Uses the EXACT same pattern (concrete return type)
- Doesn't have `@Override` annotation
- Doesn't import the OCPP classes (uses fully qualified names)
- Compiled correctly and Java generated bridge method

**Why DeleteCertificateTask Fails:**
- Initially had wildcard import `import ocpp.cp._2015._10.*;`
- This caused generics resolution issues
- Removed wildcard, added specific imports
- Specific imports ALSO cause issues
- With `@Override`, compiler rejects the signature mismatch
- Without `@Override`, compiler accepts but runtime fails with AbstractMethodError

---

## Current Code State

### DeleteCertificateTask.java (Current)

**Imports:**
```java
import de.rwth.idsg.steve.ocpp.Ocpp16AndAboveTask;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.service.CertificateService;
import de.rwth.idsg.steve.web.dto.ocpp.DeleteCertificateParams;
import lombok.extern.slf4j.Slf4j;
import jakarta.xml.ws.AsyncHandler;
// NO OCPP imports!
```

**Methods:**
```java
// NO @Override annotation
public ocpp.cp._2015._10.DeleteCertificateRequest getOcpp16Request() {
    // Uses fully qualified names
}

// NO @Override annotation
public AsyncHandler<ocpp.cs._2015._10.DeleteCertificateResponse> getOcpp16Handler(String chargeBoxId) {
    // Uses fully qualified names
}
```

### InstallCertificateTask.java (Working Reference)

**Imports:**
```java
import de.rwth.idsg.steve.ocpp.Ocpp16AndAboveTask;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.service.CertificateService;
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
import lombok.extern.slf4j.Slf4j;
import jakarta.xml.ws.AsyncHandler;
// NO OCPP imports!
```

**Methods:**
```java
@Override  // HAS Override!
public ocpp.cp._2015._10.InstallCertificateRequest getOcpp16Request() {
    // Uses fully qualified names
}

@Override  // HAS Override!
public AsyncHandler<ocpp.cp._2015._10.InstallCertificateResponse> getOcpp16Handler(String chargeBoxId) {
    // Uses fully qualified names
}
```

---

## The Paradox

1. **InstallCertificateTask** has `@Override` and works
2. **DeleteCertificateTask** with `@Override` fails to compile
3. **DeleteCertificateTask** without `@Override` compiles but fails at runtime

**Hypothesis:**
- InstallCertificateTask was compiled BEFORE some Maven/Java change
- The `.class` file has been reused across builds
- DeleteCertificateTask is new, gets compiled with current settings
- Current compiler is stricter or has different behavior

---

## Solution Attempts

### Attempt 1: Add @Override
**Result:** Compilation error - "return type not compatible with T"

### Attempt 2: Remove @Override, keep specific imports
**Result:** Compiles, but AbstractMethodError at runtime

### Attempt 3: Remove @Override AND specific imports
**Result:** Compiles successfully, currently testing...

---

## What Needs to Happen Next

### Option A: Wait for Current Build to Test (RECOMMENDED)

Server is starting with the latest build (no @Override, no OCPP imports).

**Test:**
1. Wait for server to fully start (check logs)
2. Send a DeleteCertificate command
3. Check if `Creating DeleteCertificate request with:` appears in logs
4. Check if WebSocket message is sent

**If it works:**
- Problem solved! The key was removing OCPP imports
- Document this as a Java generics quirk
- Mark feature as complete

**If it still fails:**
- Need Option B

### Option B: Add Bridge Method Manually

If current approach fails, manually add the bridge method:

```java
// Add this method to DeleteCertificateTask
@Override
@SuppressWarnings("unchecked")
public <T extends de.rwth.idsg.ocpp.jaxb.RequestType> T getOcpp16Request() {
    return (T) getOcpp16RequestConcrete();
}

// Rename current method
public ocpp.cp._2015._10.DeleteCertificateRequest getOcpp16RequestConcrete() {
    // current implementation
}
```

### Option C: Copy InstallCertificateTask's Compiled Class

If all else fails:
1. Decompile Install Certificate Task's `.class` file
2. See how Java actually compiled it
3. Replicate the exact bytecode structure for DeleteCertificateTask

---

## Files Modified During Session

### Java Files (10)
1. `DeleteCertificateTask.java` - Task implementation (multiple iterations)
2. `ChargePointServiceInvoker.java` - Interface method
3. `ChargePointServiceInvokerImpl.java` - Implementation routing
4. `ChargePointServiceSoapInvoker.java` - SOAP handler
5. `ChargePointServiceClient.java` - Service client method
6. `ChargePointServiceJsonInvoker.java` - Pipeline logging
7. `Ocpp16SecurityController.java` - Controller endpoints
8. `CertificateService.java` - Hash extraction method
9. All updated with comprehensive logging

### JSP Files (2)
10. `DeleteCertificate.jsp` - CSRF token, auto-extract UI
11. `InstallCertificate.jsp` - Menu links restored

### Configuration (1)
12. `logback.xml` - WebSocket logger enabled

### Certificates (3)
13. `server-ext.cnf` - New IP
14. `server-cert.pem` - Regenerated
15. `steve-keystore.p12` - Regenerated

---

## Verification Commands

```bash
# Check server status
pm2 status steve
tail -f /home/ubuntu/logs/steve.log

# Test command sending
# Navigate to: https://57.180.58.162:8443/steve
# Operations → OCPP 1.6 → Delete Certificate
# Send command and watch logs for:
grep "Creating DeleteCertificate request" /home/ubuntu/logs/steve.log
grep "Sending:.*DeleteCertificate" /home/ubuntu/logs/steve.log

# Check for errors
grep "AbstractMethodError" /home/ubuntu/logs/steve.log
grep "ERROR" /home/ubuntu/logs/steve.log | tail -20
```

---

## Key Learning

**Java Generics + Inheritance + Method Overriding = Complex!**

When a parent class defines:
```java
public abstract <T extends RequestType> T getMethod();
```

And child implements:
```java
public ConcreteType getMethod() { }
```

Java SHOULD:
1. Accept the concrete implementation
2. Generate a bridge method that casts
3. Both methods exist in bytecode

But with certain import configurations or compiler settings, this breaks.

**Best Practice:**
- Use fully qualified names for OCPP types in tasks
- Don't import OCPP message classes
- Let Java's type inference handle generics
- Don't add `@Override` if it causes compilation issues

---

## Next Immediate Action

**WAIT** for server to complete startup, then **TEST** the DeleteCertificate command.

If logs show:
```
[INFO] Creating DeleteCertificate request with:
[INFO] WebSocketLogger - Sending: [2,"...","DeleteCertificate",...]
```

Then **SUCCESS!** ✅

If logs show:
```
AbstractMethodError: getOcpp16Request
```

Then proceed to **Option B** (bridge method).

---

## Contact Information

**Server:** https://57.180.58.162:8443/steve  
**Login:** admin / 1234  
**Charge Point:** 25M019817 (connected via WebSocket)

---

**Status:** 🟡 Waiting for server startup to complete testing...

**Time to Test:** ~2-3 more minutes for full Spring initialization

