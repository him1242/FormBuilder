    function parseFormPayload(raw) {
        if (raw === undefined || raw === null || raw === '') {
            return {};
        }
        try {
            return typeof raw === 'string' ? JSON.parse(raw) : raw;
        } catch (e) {
            console.error('Unable to parse preview payload', e);
            return {};
        }
    }

    jQuery(function($) {


        // Use the formString variable defined in the HTML
        var formData = parseFormPayload(typeof formString === 'undefined' ? '{}' : formString);

        // Ensure formData is an array or string, as expected by formRender
        var formDataString = JSON.stringify(formData.jsonData || []);

        $('.formRender').formRender({
            formData: formDataString,
            dataType: 'json',
            render: true
        });





    });

       function resizeWindow(width, height) {
                window.resizeTo(width, height);
            }
