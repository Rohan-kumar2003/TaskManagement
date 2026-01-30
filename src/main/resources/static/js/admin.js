const API_BASE = "http://localhost:8080/api";
let gridApi;
let adminId;

$(document).ready(function() {
    // Check authentication
    if (!sessionStorage.getItem('userId') || sessionStorage.getItem('role') !== 'ADMIN') {
        window.location.href = '/';
        return;
    }
    
    adminId = sessionStorage.getItem('userId');
    $('#adminName').text(sessionStorage.getItem('fullName'));
    $('#assignedBy').val(adminId);
    
    initializeGrid();
    loadWorkers();
    loadAllTasks();
    loadDashboard();
    
    $('#taskForm').submit(function(e) {
        e.preventDefault();
        saveTask();
    });
});

function initializeGrid() {
    const gridOptions = {
        columnDefs: [
            { field: "id", headerName: "ID", width: 70 },
            { field: "title", headerName: "Task Title", flex: 2 },
            { 
                field: "assignedToName", 
                headerName: "Assigned To", 
                width: 150 
            },
            { 
                field: "priority", 
                headerName: "Priority", 
                width: 120,
                cellRenderer: params => `<span class="priority-${params.value}">${params.value}</span>`
            },
            { 
                field: "status", 
                headerName: "Status", 
                width: 140,
                cellRenderer: params => `<span class="status-${params.value}">${params.value.replace('_', ' ')}</span>`
            },
            { field: "dueDate", headerName: "Due Date", width: 120 },
            { 
                headerName: "Actions", 
                width: 150,
                cellRenderer: params => `
                    <div class="action-btns">
                        <button class="action-btn edit" onclick="editTask(${params.data.id})">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn delete" onclick="deleteTask(${params.data.id})">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                `,
                sortable: false,
                filter: false
            }
        ],
        defaultColDef: {
            sortable: true,
            resizable: true,
            filter: true
        },
        rowHeight: 50,
        pagination: true,
        paginationPageSize: 15
    };

    const gridDiv = document.querySelector('#taskGrid');
    gridApi = agGrid.createGrid(gridDiv, gridOptions);
}

function loadWorkers() {
    $.ajax({
        url: `${API_BASE}/users/workers`,
        method: 'GET',
        success: function(workers) {
            const select = $('#assignedTo');
            select.html('<option value="">Select Worker</option>');
            workers.forEach(worker => {
                select.append(`
                    <option value="${worker.id}">
                        ${worker.fullName} (${worker.department})
                    </option>
                `);
            });
        },
        error: function(xhr) {
            console.error('Error loading workers:', xhr);
        }
    });
}

function loadAllTasks() {
    $.ajax({
        url: `${API_BASE}/tasks/admin/${adminId}`,
        method: 'GET',
        success: function(data) {
            gridApi.setGridOption('rowData', data);
            updateFilterButtons('all');
        },
        error: function(xhr) {
            console.error('Error loading tasks:', xhr);
        }
    });
}

function filterByStatus(status) {
    $.ajax({
        url: `${API_BASE}/tasks/filter`,
        method: 'GET',
        data: {
            userId: adminId,
            role: 'ADMIN',
            status: status
        },
        success: function(data) {
            gridApi.setGridOption('rowData', data);
            updateFilterButtons(status);
        },
        error: function(xhr) {
            console.error('Error filtering tasks:', xhr);
        }
    });
}

function loadDashboard() {
    $.ajax({
        url: `${API_BASE}/tasks/summary`,
        method: 'GET',
        data: {
            userId: adminId,
            role: 'ADMIN'
        },
        success: function(data) {
            $('#totalTasks').text(data.totalTasks || 0);
            $('#completedTasks').text(data.completedTasks || 0);
            $('#inProgressTasks').text(data.inProgressTasks || 0);
            $('#overdueTasks').text(data.overdueTasks || 0);
        },
        error: function(xhr) {
            console.error('Error loading dashboard:', xhr);
        }
    });
}

function saveTask() {
    const taskId = $('#taskId').val();
    const taskData = {
        title: $('#title').val(),
        description: $('#description').val(),
        priority: $('#priority').val(),
        status: 'ASSIGNED',
        assignedBy: adminId,
        assignedTo: $('#assignedTo').val(),
        dueDate: $('#dueDate').val() || null
    };
    
    const method = taskId ? 'PUT' : 'POST';
    const url = taskId ? `${API_BASE}/tasks/${taskId}` : `${API_BASE}/tasks`;
    
    $.ajax({
        url: url,
        method: method,
        contentType: 'application/json',
        data: JSON.stringify(taskData),
        success: function() {
            alert(taskId ? 'Task updated successfully!' : 'Task assigned successfully!');
            resetForm();
            loadAllTasks();
            loadDashboard();
        },
        error: function(xhr) {
            alert('Error: ' + (xhr.responseText || 'Failed to save task'));
        }
    });
}

function editTask(id) {
    $.ajax({
        url: `${API_BASE}/tasks/${id}`,
        method: 'GET',
        success: function(task) {
            $('#taskId').val(task.id);
            $('#title').val(task.title);
            $('#description').val(task.description);
            $('#priority').val(task.priority);
            $('#assignedTo').val(task.assignedTo);
            $('#dueDate').val(task.dueDate);
            
            $('#formTitle').text('Edit Task');
            $('#submitBtnText').text('Update Task');
            
            $('.right-panel').get(0).scrollIntoView({ behavior: 'smooth' });
        },
        error: function(xhr) {
            alert('Failed to load task details');
        }
    });
}

function deleteTask(id) {
    if (!confirm('Are you sure you want to delete this task?')) {
        return;
    }
    
    $.ajax({
        url: `${API_BASE}/tasks/${id}`,
        method: 'DELETE',
        success: function() {
            alert('Task deleted successfully!');
            loadAllTasks();
            loadDashboard();
        },
        error: function(xhr) {
            alert('Failed to delete task');
        }
    });
}

function resetForm() {
    $('#taskForm')[0].reset();
    $('#taskId').val('');
    $('#assignedBy').val(adminId);
    $('#formTitle').text('Assign New Task');
    $('#submitBtnText').text('Assign Task');
}

function updateFilterButtons(active) {
    $('.filter-btn').removeClass('active');
    // You can enhance this to properly track active buttons
}

function logout() {
    sessionStorage.clear();
    window.location.href = '/';
}
