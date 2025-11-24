# 🔒 Updated Implementation Plan
## OCPP 1.6 InstallCertificate with File Upload UI

**Date Updated**: November 20, 2025  
**Change**: Enhanced UI with file upload capability (user preference)  
**Status**: Ready to Start

---

## What Changed

### Original Plan
- Basic textarea for copy/paste certificate content
- Minimal JavaScript
- Total UI effort: ~1 week

### Updated Plan ✅
- **File upload capability** (.pem, .crt, .cer files)
- **Alternative paste option** (for power users)
- **Live validation** (PEM format, character count)
- **Enhanced JavaScript** for better UX
- Total UI effort: ~1.5 weeks

---

## Updated Timeline

### Phase 1: Foundation (2-3 weeks) - UNCHANGED

| Task | Days | Details |
|------|------|---------|
| Extend ocpp-jaxb | 3-5 | Add certificate types to OCPP 1.6 |
| Database schema | 2 | Certificate storage tables |
| InstallCertificateTask | 3 | Core task implementation |
| Unit tests | 2 | Task & validation tests |

### Phase 2: Core Implementation (4-5 weeks) - **UPDATED**

| Task | Days | Details | Change |
|------|------|---------|--------|
| Certificate tasks | 5-7 | Remaining cert operations | - |
| Service layer | 3 | Certificate validation, storage | - |
| Repository layer | 2 | Database operations | - |
| Web controllers | 3 | Spring MVC controllers | - |
| **JSP views with file upload** | **4-5** | Enhanced UI | **+1 day** |

### Phase 3 & 4: Unchanged
- Security events: 2 weeks
- Testing & docs: 2 weeks

**Total Updated Estimate: 8-11 weeks** (was 8-10 weeks)

---

## Enhanced JSP Implementation

### Key Features Added

1. **File Upload Component**
```jsp
<input type="file" accept=".pem,.crt,.cer,.cert" 
       onchange="loadCertificateFile(this)"/>
```

2. **JavaScript File Reader**
```javascript
function loadCertificateFile(input) {
    const file = input.files[0];
    const reader = new FileReader();
    reader.onload = function(e) {
        $('#certificate').val(e.target.result);
        validateCertFormat();
    };
    reader.readAsText(file);
}
```

3. **Live Validation**
```javascript
function validateCertFormat() {
    const cert = $('#certificate').val().trim();
    if (cert.includes('-----BEGIN CERTIFICATE-----') && 
        cert.includes('-----END CERTIFICATE-----')) {
        // Show success message
    }
}
```

4. **Character Counter**
```javascript
function updateCharCount() {
    const length = $('#certificate').val().length;
    $('#charCount').text(length + ' / 5,500 characters');
}
```

---

## User Workflows

### Primary Workflow: File Upload (Recommended)

```
1. Navigate to: Operations → v1.6 → Security → Install Certificate

2. Select target charge points
   [x] CP-SITE-001
   [x] CP-SITE-002
   
3. Choose certificate type
   (•) Central System Root Certificate
   
4. Upload certificate file
   [Choose File] → Select ca-root-cert.pem
   ✅ Valid PEM format detected (1,245 / 5,500 chars)
   
5. Click [Install Certificate]

6. View task results
   ✓ CP-SITE-001: Accepted
   ✓ CP-SITE-002: Accepted
```

### Alternative Workflow: Copy/Paste (For Power Users)

```
1. Navigate to: Operations → v1.6 → Security → Install Certificate

2. Select target charge points

3. Choose certificate type

4. Paste certificate in textarea
   - Copy from terminal: cat ca-root-cert.pem
   - Paste into textarea (Ctrl+V)
   - Auto-validation shows status
   
5. Click [Install Certificate]

6. View task results
```

---

## Updated File Structure

### New Files Created

```
src/main/resources/webapp/WEB-INF/views/op16/security/
├── InstallCertificate.jsp          ← ENHANCED with file upload
├── GetInstalledCertificateIds.jsp
├── DeleteCertificate.jsp
└── SecurityEvents.jsp

src/main/java/.../web/controller/
└── Ocpp16SecurityController.java   ← Handles multipart form

src/main/java/.../web/dto/ocpp/
└── InstallCertificateParams.java   ← Updated for file upload
```

### Updated Controller for File Upload

```java
@Controller
@RequestMapping("/manager/operations/v1.6/security")
public class Ocpp16SecurityController extends Ocpp16Controller {
    
    @RequestMapping(value = "/InstallCertificate", method = RequestMethod.POST)
    public String postInstallCertificate(
            @Valid @ModelAttribute("params") InstallCertificateParams params,
            @RequestParam(value = "certFile", required = false) MultipartFile certFile,
            BindingResult result, 
            Model model) {
        
        // If file is uploaded, read and set certificate content
        if (certFile != null && !certFile.isEmpty()) {
            try {
                String certContent = new String(certFile.getBytes(), StandardCharsets.UTF_8);
                params.setCertificate(certContent);
            } catch (IOException e) {
                result.rejectValue("certificate", "error.certificate", 
                    "Failed to read certificate file: " + e.getMessage());
            }
        }
        
        if (result.hasErrors()) {
            setCommonAttributes(model);
            return "op16/security/InstallCertificate";
        }
        
        int taskId = chargePointServiceClient.installCertificate(params);
        return "redirect:/manager/operations/tasks/" + taskId;
    }
}
```

---

## Dependencies Added

### Maven Dependencies (pom.xml)

```xml
<!-- Already included in Spring Boot / Spring MVC -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-web</artifactId>
    <!-- Includes MultipartFile support -->
</dependency>

<!-- If needed for enhanced validation -->
<dependency>
    <groupId>commons-fileupload</groupId>
    <artifactId>commons-fileupload</artifactId>
    <version>1.5</version>
</dependency>
```

### Spring Configuration

```java
// In your Spring configuration
@Bean
public CommonsMultipartResolver multipartResolver() {
    CommonsMultipartResolver resolver = new CommonsMultipartResolver();
    resolver.setMaxUploadSize(10485760); // 10MB max
    return resolver;
}
```

---

## Testing Updates

### Additional Test Cases for File Upload

```java
@Test
void testFileUploadValid() {
    MockMultipartFile certFile = new MockMultipartFile(
        "certFile", 
        "ca-root.pem", 
        "application/x-pem-file",
        "-----BEGIN CERTIFICATE-----\n...".getBytes()
    );
    
    mockMvc.perform(multipart("/manager/operations/v1.6/security/InstallCertificate")
            .file(certFile)
            .param("certificateType", "CentralSystemRootCertificate"))
        .andExpect(status().is3xxRedirection());
}

@Test
void testFileUploadTooLarge() {
    byte[] largeCert = new byte[6000]; // Exceeds 5500 char limit
    MockMultipartFile certFile = new MockMultipartFile(
        "certFile", 
        "large-cert.pem", 
        "application/x-pem-file",
        largeCert
    );
    
    mockMvc.perform(multipart("/manager/operations/v1.6/security/InstallCertificate")
            .file(certFile))
        .andExpect(status().isOk())
        .andExpect(model().hasErrors());
}

@Test
void testFileUploadInvalidFormat() {
    MockMultipartFile certFile = new MockMultipartFile(
        "certFile", 
        "invalid.txt", 
        "text/plain",
        "This is not a certificate".getBytes()
    );
    
    mockMvc.perform(multipart("/manager/operations/v1.6/security/InstallCertificate")
            .file(certFile))
        .andExpect(status().isOk())
        .andExpect(model().attributeHasFieldErrors("params", "certificate"));
}
```

---

## Validation Enhancements

### Custom Validator for Certificate

```java
package de.rwth.idsg.steve.web.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.security.cert.CertificateFactory;
import java.io.ByteArrayInputStream;

public class PemCertificateValidator implements ConstraintValidator<ValidPemCertificate, String> {
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true; // Let @NotBlank handle empty values
        }
        
        // Check basic PEM format
        if (!value.contains("-----BEGIN CERTIFICATE-----") || 
            !value.contains("-----END CERTIFICATE-----")) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Certificate must be in PEM format with BEGIN and END markers")
                .addConstraintViolation();
            return false;
        }
        
        // Check size
        if (value.length() > 5500) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Certificate exceeds maximum length of 5500 characters")
                .addConstraintViolation();
            return false;
        }
        
        // Validate X.509 format
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            cf.generateCertificate(new ByteArrayInputStream(value.getBytes()));
            return true;
        } catch (Exception e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                "Invalid X.509 certificate: " + e.getMessage())
                .addConstraintViolation();
            return false;
        }
    }
}
```

### Updated DTO with Validation

```java
@Setter
@Getter
public class InstallCertificateParams extends MultipleChargePointSelect {

    @NotNull(message = "Certificate Type is required")
    private CertificateUseEnumType certificateType;

    @NotBlank(message = "Certificate is required")
    @ValidPemCertificate // Custom validator
    private String certificate;

    public enum CertificateUseEnumType {
        CentralSystemRootCertificate,
        ManufacturerRootCertificate
    }
}
```

---

## Security Considerations

### File Upload Security

1. **File Size Limit**
   - Maximum 10KB (enough for 5500 char certificate)
   - Prevents denial-of-service attacks

2. **File Type Validation**
   - Accept only: .pem, .crt, .cer, .cert
   - Content-type checking
   - Magic number validation

3. **Content Validation**
   - Parse as X.509 before accepting
   - Reject malformed certificates
   - Reject non-certificate files

4. **No File Storage**
   - File content read into memory
   - Validated and discarded
   - Only validated certificate stored in DB

### Implementation

```java
private void validateCertificateFile(MultipartFile file) throws ValidationException {
    // Check file size
    if (file.getSize() > 10240) { // 10KB
        throw new ValidationException("File too large");
    }
    
    // Check filename extension
    String filename = file.getOriginalFilename();
    if (!filename.matches(".*\\.(pem|crt|cer|cert)$")) {
        throw new ValidationException("Invalid file type");
    }
    
    // Check content type
    String contentType = file.getContentType();
    if (!contentType.contains("pem") && !contentType.contains("x-") && 
        !contentType.contains("text")) {
        throw new ValidationException("Invalid content type");
    }
    
    // Parse as certificate
    try {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        cf.generateCertificate(new ByteArrayInputStream(content.getBytes()));
    } catch (Exception e) {
        throw new ValidationException("Invalid certificate: " + e.getMessage());
    }
}
```

---

## Updated Effort Breakdown

### Detailed Task List with File Upload

| Component | Original | Updated | Difference |
|-----------|----------|---------|------------|
| **Backend** | | | |
| OCPP types | 3-5 days | 3-5 days | - |
| Database | 2 days | 2 days | - |
| Task implementation | 3 days | 3 days | - |
| Service layer | 3 days | 3 days | - |
| Repository | 2 days | 2 days | - |
| **Frontend** | | | |
| Controllers | 3 days | 3.5 days | +0.5 (multipart) |
| JSP views | 3 days | 4 days | +1 (file upload) |
| JavaScript | 1 day | 2 days | +1 (validation) |
| CSS | 1 day | 1 day | - |
| **Testing** | | | |
| Unit tests | 2 days | 2.5 days | +0.5 (file tests) |
| Integration | 3 days | 3 days | - |
| **Documentation** | 3 days | 3 days | - |
| **TOTAL** | **29-31 days** | **32-34 days** | **+3 days** |

---

## Advantages of File Upload Approach

### User Benefits

✅ **Ease of Use**
- Click "Choose File" vs copy/paste
- No risk of copying partial certificate
- Works better on mobile devices

✅ **Error Prevention**
- Auto-loads entire file content
- No whitespace issues from paste
- File validation before submit

✅ **Professional UX**
- Matches industry standard (AWS, Azure, etc.)
- Familiar to system administrators
- Reduces user training time

✅ **Flexibility**
- Still supports paste for power users
- Works with any certificate location
- Command-line friendly (curl upload)

### Developer Benefits

✅ **Validation**
- Can validate file before reading
- Better error messages
- Server-side file type checking

✅ **Maintenance**
- Standard Spring multipart handling
- Well-tested libraries
- Easy to extend (e.g., bulk upload)

---

## Rollout Plan

### Phase 1A: Basic File Upload (Week 1-2)
- Implement file upload UI
- Add basic validation
- Test with sample certificates
- **Deliverable**: Working file upload

### Phase 1B: Enhanced Validation (Week 3)
- Add PEM format validation
- Add character counter
- Add preview functionality
- **Deliverable**: Production-ready UI

### Phase 1C: Polish & Test (Week 4)
- Cross-browser testing
- Mobile device testing
- Security review
- **Deliverable**: Tested & secure

---

## Quick Start Guide for Implementation

### Step 1: Update JSP (Day 1)
```bash
cd /opt/steve
vi src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp
# Copy the enhanced JSP from implementation plan
```

### Step 2: Update Controller (Day 1)
```bash
vi src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java
# Add MultipartFile parameter
# Add file reading logic
```

### Step 3: Add JavaScript (Day 2)
```bash
vi src/main/resources/webapp/static/js/certificate-upload.js
# Add file upload handlers
# Add validation functions
```

### Step 4: Add CSS (Day 2)
```bash
vi src/main/resources/webapp/static/css/style.css
# Add certificate-specific styles
```

### Step 5: Test (Day 3)
```bash
# Start SteVe
java -jar target/steve.jar

# Test file upload
# Test paste method
# Test validation
```

---

## Migration Notes

### For Existing Users

If you've started implementation with the basic version:

1. **JSP Update**: Replace textarea-only version with file upload version
2. **Controller**: Add `@RequestParam MultipartFile certFile`
3. **JavaScript**: Add file reader functions
4. **Testing**: Update test cases for multipart

**Effort**: ~0.5 days to migrate from basic to file upload

---

## Success Criteria

### Phase 1 Success (File Upload Working)
- ✅ Can upload .pem file from filesystem
- ✅ Certificate content loads into form
- ✅ Validation works (format, size)
- ✅ Submit sends certificate to charge point
- ✅ Response shown in task view

### Production Ready
- ✅ All file formats supported (.pem, .crt, .cer)
- ✅ File size validation working
- ✅ PEM format validation working
- ✅ Character counter updating
- ✅ Paste alternative working
- ✅ Cross-browser compatible
- ✅ Security review passed

---

## Next Steps to Start

### Today
1. ✅ Review updated implementation plan (this document)
2. ⬜ Set up development environment
3. ⬜ Clone/fork ocpp-jaxb repository

### This Week
1. ⬜ Extend OCPP types (XSD + JAXB generation)
2. ⬜ Create database migration
3. ⬜ Implement basic InstallCertificateTask

### Next Week
1. ⬜ Implement enhanced JSP with file upload
2. ⬜ Update controller for multipart
3. ⬜ Add JavaScript validation
4. ⬜ Test end-to-end

---

## Questions Before Starting?

### Common Questions Addressed

**Q: Can users still paste certificates?**  
A: Yes! File upload is primary method, paste is alternative.

**Q: What file formats are supported?**  
A: .pem, .crt, .cer, .cert (all PEM-encoded X.509)

**Q: Is the file stored on server?**  
A: No, file content is read into memory, validated, then only the certificate string is stored in database.

**Q: What's the size limit?**  
A: 5,500 characters (OCPP spec limit), approximately 5-6KB file size.

**Q: Does this work on mobile?**  
A: Yes, file input works on mobile browsers (allows selecting from camera/files).

---

## Summary of Changes

| Aspect | Original Plan | Updated Plan |
|--------|--------------|--------------|
| **UI Method** | Textarea only | File upload + textarea |
| **JavaScript** | Minimal | Enhanced validation |
| **Validation** | Server-side only | Client + server-side |
| **UX** | Basic | Professional |
| **Effort** | 8-10 weeks | 8-11 weeks |
| **Cost** | ~$12-20k | ~$13-21k |

**Net Impact**: +1 week effort, significantly better UX

---

## Approval to Proceed

✅ **Ready to start implementation with file upload approach**

All planning documents updated:
- ✅ OCPP16_SECURITY_IMPLEMENTATION_PLAN.md
- ✅ IMPLEMENTATION_SUMMARY.md  
- ✅ UI_GUIDE.md
- ✅ This document (UPDATED_IMPLEMENTATION_PLAN.md)

**Next Action**: Set up development environment and begin Phase 1

---

**Document Version**: 2.0 (Updated)  
**Last Updated**: November 20, 2025  
**Status**: Ready for Implementation ✅

